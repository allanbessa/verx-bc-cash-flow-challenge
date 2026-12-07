package com.cashflow.lancamentos.controller;

import com.cashflow.lancamentos.model.LancamentoRequest;
import com.cashflow.lancamentos.model.LancamentoResponse;
import com.cashflow.lancamentos.service.LancamentoService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Disponibiliza endpoints REST para registro, consulta
 * e compensação de lançamentos financeiros.
 */
@RestController
@RequestMapping("/lancamentos")
public class LancamentoController {

    private final LancamentoService service;

    public LancamentoController(LancamentoService service) {
        this.service = service;
    }

    /**
     * Registra lançamento financeiro de forma idempotente.
     *
     * @param idIdempotencia identificador da operação
     * @param request dados do lançamento
     * @return lançamento registrado ou anteriormente existente
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoResponse cadastrar(
            @RequestHeader("Idempotency-Key") String idIdempotencia,
            @Valid @RequestBody LancamentoRequest request) {

        return service.cadastrar(request, idIdempotencia);
    }

    /**
     * Registra lançamento compensatório para anular
     * o efeito financeiro do lançamento original.
     *
     * @param idLancamento identificador do lançamento a compensar
     * @param idIdempotencia identificador da operação
     * @return lançamento compensatório
     */
    @PostMapping("/{idLancamento}/compensacao")
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoResponse compensar(
            @PathVariable("idLancamento") UUID idLancamento,
            @RequestHeader("Idempotency-Key") String idIdempotencia) {

        return service.compensar(idLancamento, idIdempotencia);
    }

    /**
     * Consulta lançamentos financeiros.
     *
     * @return lista de lançamentos
     */
    @GetMapping
    public List<LancamentoResponse> consultar() {

        return service.consultar();
    }
}