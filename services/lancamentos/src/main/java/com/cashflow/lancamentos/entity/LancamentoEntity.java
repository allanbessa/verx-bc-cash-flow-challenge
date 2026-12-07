package com.cashflow.lancamentos.entity;

import com.cashflow.lancamentos.model.TipoLancamento;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Representa um lançamento financeiro persistido no banco de dados,
 * incluindo as informações de idempotência e compensação.
 */
@Entity
@Table(name = "lancamento")
public class LancamentoEntity {

    @Id
    private UUID idLancamento;

    @Enumerated(EnumType.STRING)
    private TipoLancamento tipo;

    private BigDecimal valor;
    private String descricao;
    private LocalDate dataLancamento;
    private Instant dataCriacao;
    private UUID idLancamentoCompensado;
    private String idIdempotencia;

    protected LancamentoEntity() {
    }

    /**
     * Inicializa lançamento financeiro com os dados da operação.
     *
     * @param idLancamento identificador do lançamento
     * @param tipo tipo do lançamento
     * @param valor valor financeiro do lançamento
     * @param descricao descrição da operação
     * @param dataLancamento data de referência do lançamento
     * @param dataCriacao data e hora do registro
     * @param idLancamentoCompensado identificador do lançamento original
     * @param idIdempotencia identificador de idempotência da operação
     */
    public LancamentoEntity(
            UUID idLancamento,
            TipoLancamento tipo,
            BigDecimal valor,
            String descricao,
            LocalDate dataLancamento,
            Instant dataCriacao,
            UUID idLancamentoCompensado,
            String idIdempotencia) {

        this.idLancamento = idLancamento;
        this.tipo = tipo;
        this.valor = valor;
        this.descricao = descricao;
        this.dataLancamento = dataLancamento;
        this.dataCriacao = dataCriacao;
        this.idLancamentoCompensado = idLancamentoCompensado;
        this.idIdempotencia = idIdempotencia;
    }

    public UUID getIdLancamento() {
        return idLancamento;
    }

    public TipoLancamento getTipo() {
        return tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getDataLancamento() {
        return dataLancamento;
    }

    public Instant getDataCriacao() {
        return dataCriacao;
    }

    public UUID getIdLancamentoCompensado() {
        return idLancamentoCompensado;
    }

    public String getIdIdempotencia() {
        return idIdempotencia;
    }
}