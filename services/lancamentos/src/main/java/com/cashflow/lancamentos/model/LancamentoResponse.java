package com.cashflow.lancamentos.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record LancamentoResponse(
        UUID idLancamento,
        TipoLancamento tipo,
        BigDecimal valor,
        String descricao,
        LocalDate dataLancamento,
        Instant dataCriacao,
        UUID idLancamentoCompensado
) {}