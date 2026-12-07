package com.cashflow.lancamentos.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Dados de lançamento financeiro retornados pelas operações da API.
 *
 * @param idLancamento identificador do lançamento
 * @param tipo tipo do lançamento
 * @param valor valor financeiro do lançamento
 * @param descricao descrição da operação
 * @param dataLancamento data de referência do lançamento
 * @param dataCriacao data e hora do registro
 * @param idLancamentoCompensado identificador do lançamento original,
 *        quando se tratar de uma compensação
 */
public record LancamentoResponse(

        UUID idLancamento,
        TipoLancamento tipo,
        BigDecimal valor,
        String descricao,
        LocalDate dataLancamento,
        Instant dataCriacao,
        UUID idLancamentoCompensado

) {
}