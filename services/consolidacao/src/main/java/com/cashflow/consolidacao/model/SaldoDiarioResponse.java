package com.cashflow.consolidacao.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Representa os valores financeiros consolidados
 * por data de lançamento.
 *
 * @param dataLancamento data de referência da consolidação
 * @param totalCreditos total de créditos
 * @param totalDebitos total de débitos
 * @param saldo diferença entre créditos e débitos
 * @param dataAtualizacao data e hora da última atualização
 */
public record SaldoDiarioResponse(

        LocalDate dataLancamento,
        BigDecimal totalCreditos,
        BigDecimal totalDebitos,
        BigDecimal saldo,
        Instant dataAtualizacao

) {
}