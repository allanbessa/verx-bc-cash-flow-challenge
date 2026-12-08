package com.cashflow.consolidacao.service;

import com.cashflow.consolidacao.entity.EventoProcessadoEntity;
import com.cashflow.consolidacao.entity.SaldoDiarioEntity;
import com.cashflow.consolidacao.model.EventoLancamentoRegistrado;
import com.cashflow.consolidacao.model.SaldoDiarioResponse;
import com.cashflow.consolidacao.repository.EventoProcessadoRepository;
import com.cashflow.consolidacao.repository.SaldoDiarioRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Operações de consolidação financeira para assegurar
 * a atualização dos saldos diários e a idempotência dos eventos.
 */
@Service
public class ConsolidacaoService {

    private final SaldoDiarioRepository saldoRepository;
    private final EventoProcessadoRepository eventoRepository;
    private final EntityManager entityManager;

    public ConsolidacaoService(
            SaldoDiarioRepository saldoRepository,
            EventoProcessadoRepository eventoRepository,
            EntityManager entityManager) {

        this.saldoRepository = saldoRepository;
        this.eventoRepository = eventoRepository;
        this.entityManager = entityManager;
    }

    /**
     * Processa um evento financeiro e atualiza o saldo diário,
     * impedindo sua contabilização em duplicidade.
     *
     * @param evento evento financeiro recebido
     */
    @Transactional
    public void processar(EventoLancamentoRegistrado evento) {

        validarEvento(evento);

        if (eventoRepository.existsById(evento.idEvento())) {
            return;
        }

        SaldoDiarioEntity saldo = saldoRepository
                .findById(evento.dataLancamento())
                .orElseGet(() -> {

                    SaldoDiarioEntity novoSaldo =
                            new SaldoDiarioEntity(evento.dataLancamento());

                    entityManager.persist(novoSaldo);

                    return novoSaldo;
                });

        switch (evento.tipo()) {

            case CREDITO -> saldo.adicionarCredito(evento.valor());

            case DEBITO -> saldo.adicionarDebito(evento.valor());
        }

        EventoProcessadoEntity eventoProcessado =
                new EventoProcessadoEntity(
                        evento.idEvento(),
                        evento.idLancamento()
                );

        entityManager.persist(eventoProcessado);
    }

    /**
     * Consulta os valores financeiros consolidados de uma data.
     *
     * @param dataLancamento data de referência da consolidação
     * @return saldo financeiro diário
     */
    @Transactional(readOnly = true)
    public SaldoDiarioResponse consultar(LocalDate dataLancamento) {

        return saldoRepository.findById(dataLancamento)
                .map(this::converter)
                .orElseGet(() -> new SaldoDiarioResponse(
                        dataLancamento,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        null
                ));
    }

    /**
     * Verifica a compatibilidade do contrato e os dados
     * necessários para o processamento financeiro.
     *
     * @param evento evento financeiro recebido
     */
    private void validarEvento(EventoLancamentoRegistrado evento) {

        if (evento == null
                || evento.idEvento() == null
                || evento.idLancamento() == null
                || evento.tipo() == null
                || evento.valor() == null
                || evento.valor().signum() <= 0
                || evento.dataLancamento() == null
                || evento.dataCriacao() == null
                || evento.versaoEvento() != 1
                || !"LANCAMENTO_REGISTRADO".equals(evento.tipoEvento())) {

            throw new IllegalArgumentException(
                    "Evento financeiro invalido ou incompativel"
            );
        }
    }

    private SaldoDiarioResponse converter(SaldoDiarioEntity entity) {

        return new SaldoDiarioResponse(
                entity.getDataLancamento(),
                entity.getTotalCreditos(),
                entity.getTotalDebitos(),
                entity.calcularSaldo(),
                entity.getDataAtualizacao()
        );
    }
}