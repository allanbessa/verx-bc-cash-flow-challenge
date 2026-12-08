package com.cashflow.consolidacao.repository;

import com.cashflow.consolidacao.entity.SaldoDiarioEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

/**
 * Disponibiliza operações de acesso aos valores
 * financeiros consolidados por data.
 */
public interface SaldoDiarioRepository
        extends JpaRepository<SaldoDiarioEntity, LocalDate> {
}