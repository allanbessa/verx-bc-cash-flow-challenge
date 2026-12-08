package com.cashflow.lancamentos.repository;

import com.cashflow.lancamentos.entity.LancamentoEntity;
import com.cashflow.lancamentos.entity.OutboxEntity;
import com.cashflow.lancamentos.model.EventoLancamentoRegistrado;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

/**
 * Executa a inserção de lançamentos financeiros e seus respectivos
 * eventos, garantindo a atomicidade das operações.
 */
@Repository
public class LancamentoPersistence {

    private static final String TIPO_EVENTO = "LANCAMENTO_REGISTRADO";
    private static final int VERSAO_EVENTO = 1;

    private final EntityManager entityManager;
    private final JsonMapper jsonMapper;

    public LancamentoPersistence(EntityManager entityManager, JsonMapper jsonMapper) {
        this.entityManager = entityManager;
        this.jsonMapper = jsonMapper;
    }

    /**
     * Persiste o lançamento financeiro e seu evento na Outbox
     * dentro da mesma transação.
     *
     * @param entity lançamento a ser persistido
     */
    @Transactional
    public void inserir(LancamentoEntity entity) {

        entityManager.persist(entity);
        entityManager.flush();

        OutboxEntity outbox = criarEvento(entity);

        entityManager.persist(outbox);
        entityManager.flush();
    }

    /**
     * Cria o evento financeiro e serializa seu conteúdo
     * para publicação assíncrona na mensageria.
     *
     * @param entity lançamento financeiro
     * @return evento pendente de publicação
     */
    private OutboxEntity criarEvento(LancamentoEntity entity) {

        EventoLancamentoRegistrado evento = new EventoLancamentoRegistrado(
                UUID.randomUUID(),
                TIPO_EVENTO,
                VERSAO_EVENTO,
                entity.getIdLancamento(),
                entity.getTipo(),
                entity.getValor(),
                entity.getDataLancamento(),
                entity.getDataCriacao(),
                entity.getIdLancamentoCompensado()
        );

        String payload = jsonMapper.writeValueAsString(evento);

        return new OutboxEntity(
                evento.idEvento(),
                evento.idLancamento(),
                evento.tipoEvento(),
                payload,
                evento.dataCriacao()
        );
    }
}