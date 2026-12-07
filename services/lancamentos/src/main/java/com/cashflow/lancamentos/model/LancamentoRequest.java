package com.cashflow.lancamentos.model;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Dados recebidos para o registro do lançamento financeiro.
 *
 * @param tipo tipo do lançamento
 * @param valor valor financeiro do lançamento
 * @param descricao descrição da operação
 * @param dataLancamento data de referência do lançamento
 */
public record LancamentoRequest(

        @NotNull
        TipoLancamento tipo,

        @NotNull
        @Positive
        @Digits(integer = 17, fraction = 2)
        BigDecimal valor,

        @Size(max = 255)
        String descricao,

        @NotNull
        LocalDate dataLancamento

) {
}