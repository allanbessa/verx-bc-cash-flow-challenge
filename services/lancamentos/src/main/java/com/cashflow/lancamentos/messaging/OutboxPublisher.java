package com.cashflow.lancamentos.messaging;

import com.cashflow.lancamentos.entity.OutboxEntity;
import com.cashflow.lancamentos.model.StatusOutbox;
import com.cashflow.lancamentos.repository.OutboxRepository;
import com.cashflow.lancamentos.service.OutboxPublicacaoService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Consulta periodicamente os eventos da Outbox
 * e gerencia a publicação na mensageria.
 */
@Component
public class OutboxPublisher {

    private final OutboxRepository repository;
    private final OutboxPublicacaoService publicacaoService;
    private final int batchSize;

    public OutboxPublisher(
            OutboxRepository repository,
            OutboxPublicacaoService publicacaoService,
            @Value("${outbox.batch-size}") int batchSize) {

        this.repository = repository;
        this.publicacaoService = publicacaoService;
        this.batchSize = batchSize;
    }

    /**
     * Processa eventos pendentes ou em falha,
     * respeitando o tamanho do lote configurado.
     */
    @Scheduled(fixedDelayString = "${outbox.poll-interval-ms}")
    public void processarEventos() {

        List<OutboxEntity> eventos =
                repository.findByStatusInOrderByDataCriacaoAscIdEventoAsc(
                        List.of(StatusOutbox.PENDENTE, StatusOutbox.FALHA),
                        PageRequest.of(0, batchSize)
                );

        for (OutboxEntity evento : eventos) {

            boolean publicado =
                    publicacaoService.publicar(evento.getIdEvento());

            if (!publicado) {
                break; //Interrompe caso ocorra uma falha a fim de evitar outras tentativas se o SQS estiver fora.
            }
        }
    }
}