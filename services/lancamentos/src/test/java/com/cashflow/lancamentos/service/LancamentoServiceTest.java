package com.cashflow.lancamentos.service;

import com.cashflow.lancamentos.entity.LancamentoEntity;
import com.cashflow.lancamentos.model.LancamentoRequest;
import com.cashflow.lancamentos.model.LancamentoResponse;
import com.cashflow.lancamentos.model.TipoLancamento;
import com.cashflow.lancamentos.repository.LancamentoPersistence;
import com.cashflow.lancamentos.repository.LancamentoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Valida as regras de cadastro, idempotência
 * e compensação dos lançamentos financeiros.
 */
@ExtendWith(MockitoExtension.class)
class LancamentoServiceTest {

    @Mock
    private LancamentoRepository repository;

    @Mock
    private LancamentoPersistence persistence;

    @InjectMocks
    private LancamentoService service;

    private static final String ID_IDEMPOTENCIA = "teste-001";
    private static final LocalDate DATA = LocalDate.of(2026, 12, 8);
    private static final BigDecimal VALOR = new BigDecimal("500.00");

    /**
     * Verifica o cadastro de um novo lançamento.
     */
    @Test
    void deveCadastrarLancamento() {

        LancamentoRequest request = new LancamentoRequest(
                TipoLancamento.CREDITO,
                VALOR,
                "Venda",
                DATA
        );

        when(repository.findByIdIdempotencia(ID_IDEMPOTENCIA))
                .thenReturn(Optional.empty());

        LancamentoResponse response =
                service.cadastrar(request, ID_IDEMPOTENCIA);

        assertNotNull(response.idLancamento());
        assertEquals(TipoLancamento.CREDITO, response.tipo());
        assertEquals(VALOR, response.valor());

        verify(persistence).inserir(any(LancamentoEntity.class));
    }

    /**
     * Verifica se o reenvio retorna o lançamento existente
     * sem realizar uma nova inserção.
     */
    @Test
    void deveImpedirLancamentoDuplicado() {

        LancamentoEntity existente = criarLancamento();

        LancamentoRequest request = new LancamentoRequest(
                TipoLancamento.CREDITO,
                VALOR,
                "Venda",
                DATA
        );

        when(repository.findByIdIdempotencia(ID_IDEMPOTENCIA))
                .thenReturn(Optional.of(existente));

        LancamentoResponse response =
                service.cadastrar(request, ID_IDEMPOTENCIA);

        assertEquals(
                existente.getIdLancamento(),
                response.idLancamento()
        );

        verifyNoInteractions(persistence);
    }

    /**
     * Verifica a rejeição de uma operação com dados diferentes
     * utilizando um identificador de idempotência existente.
     */
    @Test
    void deveRejeitarIdempotenciaComDadosDiferentes() {

        when(repository.findByIdIdempotencia(ID_IDEMPOTENCIA))
                .thenReturn(Optional.of(criarLancamento()));

        LancamentoRequest request = new LancamentoRequest(
                TipoLancamento.CREDITO,
                new BigDecimal("700.00"),
                "Venda",
                DATA
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.cadastrar(request, ID_IDEMPOTENCIA)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verifyNoInteractions(persistence);
    }

    /**
     * Verifica a criação de um débito compensatório
     * para um lançamento de crédito.
     */
    @Test
    void deveCompensarLancamento() {

        LancamentoEntity original = criarLancamento();

        when(repository.findById(original.getIdLancamento()))
                .thenReturn(Optional.of(original));

        when(repository.findByIdIdempotencia("compensacao-001"))
                .thenReturn(Optional.empty());

        LancamentoResponse response = service.compensar(
                original.getIdLancamento(),
                "compensacao-001"
        );

        assertEquals(TipoLancamento.DEBITO, response.tipo());
        assertEquals(original.getValor(), response.valor());
        assertEquals(original.getDataLancamento(), response.dataLancamento());

        assertEquals(
                original.getIdLancamento(),
                response.idLancamentoCompensado()
        );

        verify(persistence).inserir(any(LancamentoEntity.class));
    }

    private LancamentoEntity criarLancamento() {

        return new LancamentoEntity(
                UUID.randomUUID(),
                TipoLancamento.CREDITO,
                VALOR,
                "Venda",
                DATA,
                Instant.now(),
                null,
                ID_IDEMPOTENCIA
        );
    }
}