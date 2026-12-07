package com.cashflow.lancamentos.model;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LancamentoRequest(
        @NotNull TipoLancamento tipo,
        @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal valor,
        @Size(max = 255) String descricao,
        @NotNull LocalDate dataLancamento
) {}