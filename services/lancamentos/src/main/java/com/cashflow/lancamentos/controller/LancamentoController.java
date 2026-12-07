package com.cashflow.lancamentos.controller;

import com.cashflow.lancamentos.model.LancamentoRequest;
import com.cashflow.lancamentos.model.LancamentoResponse;
import com.cashflow.lancamentos.service.LancamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lancamentos")
public class LancamentoController {

    private final LancamentoService service;

    public LancamentoController(LancamentoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoResponse cadastrar(@Valid @RequestBody LancamentoRequest request) {
        return service.cadastrar(request);
    }

    @GetMapping
    public List<LancamentoResponse> consultar() {
        return service.consultar();
    }
}