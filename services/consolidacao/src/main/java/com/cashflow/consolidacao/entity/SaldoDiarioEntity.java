package com.cashflow.consolidacao.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Representa os valores financeiros consolidados
 * por data de lançamento.
 */
@Entity
@Table(name = "saldo_diario")
public class SaldoDiarioEntity {

    @Id
    private LocalDate dataLancamento;

    private BigDecimal totalCreditos;

    private BigDecimal totalDebitos;

    private Instant dataAtualizacao;

    @Version
    private Long versao;

    protected SaldoDiarioEntity() {
    }

    /**
     * Inicializa a consolidação financeira de uma determinada data.
     *
     * @param dataLancamento data de referência dos lançamentos
     */
    public SaldoDiarioEntity(LocalDate dataLancamento) {

        this.dataLancamento = dataLancamento;
        this.totalCreditos = BigDecimal.ZERO;
        this.totalDebitos = BigDecimal.ZERO;
        this.dataAtualizacao = Instant.now();
    }

    public LocalDate getDataLancamento() {
        return dataLancamento;
    }

    public BigDecimal getTotalCreditos() {
        return totalCreditos;
    }

    public BigDecimal getTotalDebitos() {
        return totalDebitos;
    }

    public Instant getDataAtualizacao() {
        return dataAtualizacao;
    }

    public Long getVersao() {
        return versao;
    }

    /**
     * Acrescenta um crédito ao total diário.
     *
     * @param valor valor do crédito
     */
    public void adicionarCredito(BigDecimal valor) {

        this.totalCreditos = this.totalCreditos.add(valor);
        this.dataAtualizacao = Instant.now();
    }

    /**
     * Acrescenta um débito ao total diário.
     *
     * @param valor valor do débito
     */
    public void adicionarDebito(BigDecimal valor) {

        this.totalDebitos = this.totalDebitos.add(valor);
        this.dataAtualizacao = Instant.now();
    }

    /**
     * Calcula o saldo financeiro diário.
     *
     * @return diferença entre créditos e débitos
     */
    public BigDecimal calcularSaldo() {

        return totalCreditos.subtract(totalDebitos);
    }
}