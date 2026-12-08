package com.cashflow.consolidacao.service;

import com.cashflow.consolidacao.entity.EventoProcessadoEntity;
import com.cashflow.consolidacao.entity.SaldoDiarioEntity;
import com.cashflow.consolidacao.model.EventoLancamentoRegistrado;
import com.cashflow.consolidacao.model.TipoLancamento;
import com.cashflow.consolidacao.repository.EventoProcessadoRepository;
import com.cashflow.consolidacao.repository.SaldoDiarioRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Valida o processamento dos eventos financeiros,
 * o cálculo do saldo diário e a idempotência da consolidação.
 */
@ExtendWith(MockitoExtension.class)
class ConsolidacaoServiceTest {

    @Mock
    private SaldoDiarioRepository saldoRepository;

    @Mock
    private EventoProcessadoRepository eventoRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private ConsolidacaoService service;

    private static final LocalDate DATA = LocalDate.of(2026, 12, 8);

    /**
     * Verifica a criação da consolidação ao receber
     * o primeiro lançamento de uma data.
     */
    @Test
    void deveConsolidarCredito() {

        EventoLancamentoRegistrado evento =
                criarEvento(TipoLancamento.CREDITO, "500.00");

        when(eventoRepository.existsById(evento.idEvento()))
                .thenReturn(false);

        when(saldoRepository.findById(DATA))
                .thenReturn(Optional.empty());

        service.processar(evento);

        ArgumentCaptor<SaldoDiarioEntity> captor =
                ArgumentCaptor.forClass(SaldoDiarioEntity.class);

        verify(entityManager).persist(captor.capture());

        SaldoDiarioEntity saldo = captor.getValue();

        assertEquals(new BigDecimal("500.00"), saldo.getTotalCreditos());
        assertEquals(new BigDecimal("500.00"), saldo.calcularSaldo());

        verify(entityManager).persist(any(EventoProcessadoEntity.class));
    }

    /**
     * Verifica o cálculo do saldo após o processamento
     * de um lançamento de débito.
     */
    @Test
    void deveConsolidarDebito() {

        SaldoDiarioEntity saldo = new SaldoDiarioEntity(DATA);
        saldo.adicionarCredito(new BigDecimal("1000.00"));

        EventoLancamentoRegistrado evento =
                criarEvento(TipoLancamento.DEBITO, "300.00");

        when(eventoRepository.existsById(evento.idEvento()))
                .thenReturn(false);

        when(saldoRepository.findById(DATA))
                .thenReturn(Optional.of(saldo));

        service.processar(evento);

        assertEquals(new BigDecimal("1000.00"), saldo.getTotalCreditos());
        assertEquals(new BigDecimal("300.00"), saldo.getTotalDebitos());
        assertEquals(new BigDecimal("700.00"), saldo.calcularSaldo());

        verify(entityManager).persist(any(EventoProcessadoEntity.class));
    }

    /**
     * Verifica se um evento anteriormente processado
     * não é contabilizado novamente.
     */
    @Test
    void deveIgnorarEventoDuplicado() {

        EventoLancamentoRegistrado evento =
                criarEvento(TipoLancamento.CREDITO, "500.00");

        when(eventoRepository.existsById(evento.idEvento()))
                .thenReturn(true);

        service.processar(evento);

        verifyNoInteractions(saldoRepository, entityManager);
    }

    /**
     * Verifica a rejeição de eventos com valor financeiro inválido.
     */
    @Test
    void deveRejeitarEventoInvalido() {

        EventoLancamentoRegistrado evento =
                criarEvento(TipoLancamento.CREDITO, "-500.00");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.processar(evento)
        );

        verifyNoInteractions(
                saldoRepository,
                eventoRepository,
                entityManager
        );
    }

    private EventoLancamentoRegistrado criarEvento(
            TipoLancamento tipo, String valor) {

        return new EventoLancamentoRegistrado(
                UUID.randomUUID(),
                "LANCAMENTO_REGISTRADO",
                1,
                UUID.randomUUID(),
                tipo,
                new BigDecimal(valor),
                DATA,
                Instant.now(),
                null
        );
    }
}