package com.cashflow.consolidacao.controller;

import com.cashflow.consolidacao.model.SaldoDiarioResponse;
import com.cashflow.consolidacao.service.ConsolidacaoService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Disponibiliza o endpoint REST para consulta
 * da consolidação financeira diária.
 */
@RestController
@RequestMapping("/consolidacao")
public class ConsolidacaoController {

    private final ConsolidacaoService service;

    public ConsolidacaoController(ConsolidacaoService service) {
        this.service = service;
    }

    /**
     * Consulta o saldo financeiro consolidado de uma data.
     *
     * @param dataLancamento data de referência da consolidação
     * @return valores financeiros consolidados
     */
    @GetMapping("/{dataLancamento}")
    public SaldoDiarioResponse consultar(
            @PathVariable("dataLancamento")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataLancamento) {

        return service.consultar(dataLancamento);
    }
}