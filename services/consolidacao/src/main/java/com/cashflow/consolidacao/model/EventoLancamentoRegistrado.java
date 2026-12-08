package com.cashflow.consolidacao.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Define o contrato do evento financeiro recebido
 * para processamento da consolidação.
 *
 * @param idEvento identificador do evento
 * @param tipoEvento tipo do evento
 * @param versaoEvento versão do contrato
 * @param idLancamento identificador do lançamento
 * @param tipo tipo do lançamento financeiro
 * @param valor valor financeiro do lançamento
 * @param dataLancamento data de referência do lançamento
 * @param dataCriacao data e hora do registro
 * @param idLancamentoCompensado identificador do lançamento original,
 *        quando se tratar de uma compensação
 */
public record EventoLancamentoRegistrado(

        UUID idEvento,
        String tipoEvento,
        int versaoEvento,
        UUID idLancamento,
        TipoLancamento tipo,
        BigDecimal valor,
        LocalDate dataLancamento,
        Instant dataCriacao,
        UUID idLancamentoCompensado

) {
}