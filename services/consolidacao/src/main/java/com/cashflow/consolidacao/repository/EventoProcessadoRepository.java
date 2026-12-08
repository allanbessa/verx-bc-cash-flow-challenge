package com.cashflow.consolidacao.repository;

import com.cashflow.consolidacao.entity.EventoProcessadoEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Disponibiliza operações de acesso aos registros
 * de processamento dos eventos financeiros.
 */
public interface EventoProcessadoRepository
        extends JpaRepository<EventoProcessadoEntity, UUID> {
}