package com.cashflow.lancamentos.repository;

import com.cashflow.lancamentos.entity.LancamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LancamentoRepository extends JpaRepository<LancamentoEntity, UUID> {

}