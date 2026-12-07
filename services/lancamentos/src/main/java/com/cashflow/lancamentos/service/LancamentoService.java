package com.cashflow.lancamentos.service;

import com.cashflow.lancamentos.entity.LancamentoEntity;
import com.cashflow.lancamentos.model.LancamentoRequest;
import com.cashflow.lancamentos.model.LancamentoResponse;
import com.cashflow.lancamentos.repository.LancamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class LancamentoService {

    private final LancamentoRepository repository;

    public LancamentoService(LancamentoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public LancamentoResponse cadastrar(LancamentoRequest request) {

        LancamentoEntity entity = new LancamentoEntity(
                UUID.randomUUID(),
                request.tipo(),
                request.valor(),
                request.descricao(),
                request.dataLancamento(),
                Instant.now(),
                null
        );

        return converter(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<LancamentoResponse> consultar() {
        return repository.findAll()
                .stream()
                .map(this::converter)
                .toList();
    }

    private LancamentoResponse converter(LancamentoEntity entity) {
        return new LancamentoResponse(
                entity.getIdLancamento(),
                entity.getTipo(),
                entity.getValor(),
                entity.getDescricao(),
                entity.getDataLancamento(),
                entity.getDataCriacao(),
                entity.getIdLancamentoCompensado()
        );
    }
}