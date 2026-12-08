package com.cashflow.consolidacao.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Registra os eventos financeiros já processados,
 * impedindo sua contabilização em duplicidade.
 */
@Entity
@Table(name = "evento_processado")
public class EventoProcessadoEntity {

    @Id
    private UUID idEvento;

    private UUID idLancamento;

    private Instant dataProcessamento;

    protected EventoProcessadoEntity() {
    }

    /**
     * Inicializa o registro de processamento de um evento.
     *
     * @param idEvento identificador do evento
     * @param idLancamento identificador do lançamento financeiro
     */
    public EventoProcessadoEntity(UUID idEvento, UUID idLancamento) {

        this.idEvento = idEvento;
        this.idLancamento = idLancamento;
        this.dataProcessamento = Instant.now();
    }

    public UUID getIdEvento() {
        return idEvento;
    }

    public UUID getIdLancamento() {
        return idLancamento;
    }

    public Instant getDataProcessamento() {
        return dataProcessamento;
    }
}