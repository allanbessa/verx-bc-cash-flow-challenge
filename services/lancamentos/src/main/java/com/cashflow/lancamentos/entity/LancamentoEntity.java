package com.cashflow.lancamentos.entity;

import com.cashflow.lancamentos.model.TipoLancamento;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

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

    protected LancamentoEntity() {
    }

    public LancamentoEntity(UUID idLancamento,
                            TipoLancamento tipo,
                            BigDecimal valor,
                            String descricao,
                            LocalDate dataLancamento,
                            Instant dataCriacao,
                            UUID idLancamentoCompensado) {

        this.idLancamento = idLancamento;
        this.tipo = tipo;
        this.valor = valor;
        this.descricao = descricao;
        this.dataLancamento = dataLancamento;
        this.dataCriacao = dataCriacao;
        this.idLancamentoCompensado = idLancamentoCompensado;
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
}