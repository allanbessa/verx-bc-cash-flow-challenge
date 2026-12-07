package com.cashflow.lancamentos.repository;

import com.cashflow.lancamentos.entity.LancamentoEntity;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Executa a inserção de lançamentos financeiros em uma
 * transação separada do fluxo de negócio.
 */
@Repository
public class LancamentoPersistence {

    private final EntityManager entityManager;

    public LancamentoPersistence(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Persiste um novo lançamento financeiro e sincroniza
     * o contexto de persistência com a base,
     * a fim de identificar violações de integridade.
     *
     * @param entity lançamento a ser persistido
     */
    @Transactional
    public void inserir(LancamentoEntity entity) {

        entityManager.persist(entity);
        entityManager.flush();
    }
}