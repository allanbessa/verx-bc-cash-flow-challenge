package com.cashflow.lancamentos.repository;

import com.cashflow.lancamentos.entity.LancamentoEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Operações de acesso aos lançamentos financeiros persistidos na base.
 */
public interface LancamentoRepository extends JpaRepository<LancamentoEntity, UUID> {

    /**
     * Consulta um lançamento pelo identificador de idempotência.
     *
     * @param idIdempotencia identificador da operação
     * @return lançamento encontrado, quando existente
     */
    Optional<LancamentoEntity> findByIdIdempotencia(String idIdempotencia);

    /**
     * Verifica se um lançamento já possui uma operação compensatória.
     *
     * @param idLancamentoCompensado identificador do lançamento original
     * @return true quando existe um lançamento compensatório
     */
    boolean existsByIdLancamentoCompensado(UUID idLancamentoCompensado);
}