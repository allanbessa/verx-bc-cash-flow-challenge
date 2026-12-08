package com.cashflow.lancamentos.entity;

import com.cashflow.lancamentos.model.StatusOutbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Representa um evento financeiro armazenado para publicação
 * assíncrona, incluindo seu estado e número de tentativas.
 */
@Entity
@Table(name = "outbox_lancamento")
public class OutboxEntity {

    @Id
    private UUID idEvento;

    private UUID idLancamento;

    private String tipoEvento;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    private StatusOutbox status;

    private int tentativas;

    private Instant dataCriacao;

    private Instant dataPublicacao;

    protected OutboxEntity() {
    }

    /**
     * Inicializa um evento financeiro pendente de publicação.
     *
     * @param idEvento identificador do evento
     * @param idLancamento identificador do lançamento financeiro
     * @param tipoEvento tipo do evento
     * @param payload conteúdo do evento em formato JSON
     * @param dataCriacao data e hora de criação do evento
     */
    public OutboxEntity(
            UUID idEvento,
            UUID idLancamento,
            String tipoEvento,
            String payload,
            Instant dataCriacao) {

        this.idEvento = idEvento;
        this.idLancamento = idLancamento;
        this.tipoEvento = tipoEvento;
        this.payload = payload;
        this.dataCriacao = dataCriacao;
        this.status = StatusOutbox.PENDENTE;
        this.tentativas = 0;
    }

    public UUID getIdEvento() {
        return idEvento;
    }

    public UUID getIdLancamento() {
        return idLancamento;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public String getPayload() {
        return payload;
    }

    public StatusOutbox getStatus() {
        return status;
    }

    public int getTentativas() {
        return tentativas;
    }

    public Instant getDataCriacao() {
        return dataCriacao;
    }

    public Instant getDataPublicacao() {
        return dataPublicacao;
    }

    /**
     * Registra a confirmação da publicação do evento e contabiliza a tentativa realizada.
     *
     * @param dataPublicacao data e hora da publicação
     */
    public void marcarComoPublicado(Instant dataPublicacao) {

        this.status = StatusOutbox.PUBLICADO;
        this.dataPublicacao = dataPublicacao;
        this.tentativas++;
    }

    /**
     * Registra uma falha de publicação e contabiliza a tentativa realizada.
     */
    public void registrarFalha() {

        this.status = StatusOutbox.FALHA;
        this.tentativas++;
    }
}