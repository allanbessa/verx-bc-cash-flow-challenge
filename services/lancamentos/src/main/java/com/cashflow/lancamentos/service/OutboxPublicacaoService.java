package com.cashflow.lancamentos.service;

import com.cashflow.lancamentos.entity.OutboxEntity;
import com.cashflow.lancamentos.messaging.SqsPublisher;
import com.cashflow.lancamentos.model.StatusOutbox;
import com.cashflow.lancamentos.repository.OutboxRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import software.amazon.awssdk.core.exception.SdkException;

import java.time.Instant;
import java.util.UUID;

/**
 * Processa a publicação dos eventos armazenados na Outbox,
 * controlando seu estado e as tentativas de envio.
 */
@Service
public class OutboxPublicacaoService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(OutboxPublicacaoService.class);

    private final OutboxRepository repository;
    private final SqsPublisher publisher;

    public OutboxPublicacaoService(
            OutboxRepository repository,
            SqsPublisher publisher) {

        this.repository = repository;
        this.publisher = publisher;
    }

    /**
     * Publica um evento pendente e atualiza seu estado
     * de acordo com o resultado da operação.
     *
     * @param idEvento identificador do evento
     * @return true quando publicado ou quando não há necessidade
     *         de publicação, false quando ocorre uma falha
     */
    @Transactional
    public boolean publicar(UUID idEvento) {

        var resultado = repository.findByIdEvento(idEvento);

        if (resultado.isEmpty()) {
            return true;
        }

        OutboxEntity evento = resultado.get();

        if (evento.getStatus() == StatusOutbox.PUBLICADO) {
            return true;
        }

        try {

            publisher.publicar(evento.getPayload());

        } catch (SdkException ex) {

            evento.registrarFalha();

            LOGGER.warn(
                    "Falha na publicacao do evento {}. Tentativa: {}",
                    idEvento,
                    evento.getTentativas(),
                    ex
            );

            return false;
        }

        evento.marcarComoPublicado(Instant.now());

        LOGGER.info("Evento {} publicado na mensageria", idEvento);

        return true;
    }
}