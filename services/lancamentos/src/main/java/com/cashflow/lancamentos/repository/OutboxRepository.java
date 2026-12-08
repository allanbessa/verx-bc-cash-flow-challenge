package com.cashflow.lancamentos.repository;

import com.cashflow.lancamentos.entity.OutboxEntity;
import com.cashflow.lancamentos.model.StatusOutbox;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Disponibiliza operações de acesso aos eventos financeiros
 * armazenados na Outbox.
 */
public interface OutboxRepository extends JpaRepository<OutboxEntity, UUID> {

    /**
     * Consulta eventos por estado de publicação,
     * ordenados pelos mais antigos.
     *
     * @param status estados de publicação considerados na consulta
     * @param pageable configuração do limite de registros
     * @return lista de eventos encontrados
     */
    List<OutboxEntity> findByStatusInOrderByDataCriacaoAscIdEventoAsc(
            List<StatusOutbox> status,
            Pageable pageable);

    /**
     * Consulta evento com bloqueio de escrita,
     * evitando processamento simultâneo.
     *
     * @param idEvento identificador do evento
     * @return evento encontrado, quando existente
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OutboxEntity> findByIdEvento(UUID idEvento);
}