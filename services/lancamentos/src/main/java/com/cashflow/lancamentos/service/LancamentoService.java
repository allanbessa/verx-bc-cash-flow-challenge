package com.cashflow.lancamentos.service;

import com.cashflow.lancamentos.entity.LancamentoEntity;
import com.cashflow.lancamentos.model.LancamentoRequest;
import com.cashflow.lancamentos.model.LancamentoResponse;
import com.cashflow.lancamentos.model.TipoLancamento;
import com.cashflow.lancamentos.repository.LancamentoRepository;
import com.cashflow.lancamentos.repository.LancamentoPersistence;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Operações de negócio dos lançamentos financeiros para assegurar
 * a idempotência no registro das operações.
 * Mantém histórico financeiro por meio de lançamentos compensatórios.
 */
@Service
public class LancamentoService {

    private final LancamentoRepository repository;
    private final LancamentoPersistence persistence;

    public LancamentoService(LancamentoRepository repository, LancamentoPersistence persistence) {
        this.repository = repository;
        this.persistence = persistence;
    }

    /**
     * Registra um lançamento financeiro, impedindo duplicidades em caso de reenvios.
     *
     * @param request dados do lançamento
     * @param idIdempotencia identificador da operação
     * @return lançamento registrado ou anteriormente existente
     */
    public LancamentoResponse cadastrar(LancamentoRequest request, String idIdempotencia) {

        validarIdempotencia(idIdempotencia);

        LancamentoEntity entity = new LancamentoEntity(
                UUID.randomUUID(),
                request.tipo(),
                request.valor(),
                request.descricao(),
                request.dataLancamento(),
                Instant.now().truncatedTo(ChronoUnit.MICROS),
                null,
                idIdempotencia
        );

        return registrar(entity);
    }

    /**
     * Anula o efeito financeiro de um lançamento por meio de
     * um novo lançamento de mesmo valor, convertendo crédito
     * em débito ou vice-versa, sem alterar o registro original.
     *
     * @param idLancamento identificador do lançamento a compensar
     * @param idIdempotencia identificador da operação
     * @return lançamento compensatório registrado ou anteriormente existente
     */
    public LancamentoResponse compensar(UUID idLancamento, String idIdempotencia) {

        validarIdempotencia(idIdempotencia);

        LancamentoEntity original = repository.findById(idLancamento)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lancamento nao encontrado"
                ));

        if (original.getIdLancamentoCompensado() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nao e permitido compensar um lancamento compensatorio"
            );
        }

        TipoLancamento tipoCompensacao =
                original.getTipo() == TipoLancamento.CREDITO
                        ? TipoLancamento.DEBITO
                        : TipoLancamento.CREDITO;

        LancamentoEntity compensacao = new LancamentoEntity(
                UUID.randomUUID(),
                tipoCompensacao,
                original.getValor(),
                "Compensacao do lancamento " + idLancamento,
                original.getDataLancamento(),
                Instant.now().truncatedTo(ChronoUnit.MICROS),
                idLancamento,
                idIdempotencia
        );

        return registrar(compensacao);
    }

    /**
     * Consulta os lançamentos financeiros registrados.
     *
     * @return lista de lançamentos
     */
    @Transactional(readOnly = true)
    public List<LancamentoResponse> consultar() {

        return repository.findAll()
                .stream()
                .map(this::converter)
                .toList();
    }

    /**
     * Centraliza o registro idempotente dos lançamentos
     * e o tratamento de conflitos em operações concorrentes.
     *
     * @param entity lançamento a registrar
     * @return lançamento registrado ou anteriormente existente
     */
    private LancamentoResponse registrar(LancamentoEntity entity) {

        var existente = repository.findByIdIdempotencia(
                entity.getIdIdempotencia()
        );

        if (existente.isPresent()) {
            return validarReenvio(existente.get(), entity);
        }

        try {
            persistence.inserir(entity);

        } catch (DataIntegrityViolationException ex) {

            // Trata uma possível duplicidade causada por requisições concorrentes,
            // após o rollback da transação de inserção.
            var registrado = repository.findByIdIdempotencia(
                    entity.getIdIdempotencia()
            );

            if (registrado.isPresent()) {
                return validarReenvio(registrado.get(), entity);
            }

            // Impede que um lançamento seja compensado mais de uma vez.
            if (entity.getIdLancamentoCompensado() != null
                    && repository.existsByIdLancamentoCompensado(
                    entity.getIdLancamentoCompensado())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Lancamento ja compensado"
                );
            }

            throw ex;
        }

        return converter(entity);
    }

    /**
     * Verifica se o reenvio possui os mesmos dados da operação original,
     * impedindo a reutilização do identificador para operações diferentes.
     *
     * @param existente lançamento anteriormente registrado
     * @param solicitado lançamento recebido na operação atual
     * @return lançamento anteriormente registrado
     */
    private LancamentoResponse validarReenvio(LancamentoEntity existente, LancamentoEntity solicitado) {

        boolean mesmosDados =
                existente.getTipo() == solicitado.getTipo()
                        && existente.getValor().compareTo(solicitado.getValor()) == 0
                        && Objects.equals(existente.getDescricao(), solicitado.getDescricao())
                        && existente.getDataLancamento().equals(solicitado.getDataLancamento())
                        && Objects.equals(
                        existente.getIdLancamentoCompensado(),
                        solicitado.getIdLancamentoCompensado()
                );

        if (!mesmosDados) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Identificador de idempotencia ja utilizado com dados diferentes"
            );
        }

        return converter(existente);
    }

    /**
     * Valida o preenchimento e o tamanho do identificador de idempotência.
     *
     * @param idIdempotencia identificador da operação
     */
    private void validarIdempotencia(String idIdempotencia) {

        if (idIdempotencia == null || idIdempotencia.isBlank() || idIdempotencia.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identificador de idempotencia invalido"
            );
        }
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