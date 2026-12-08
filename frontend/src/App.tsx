import { useEffect, useRef, useState } from 'react';
import type { FormEvent } from 'react';

import {
  cadastrarLancamento,
  compensarLancamento,
  consultarLancamentos,
  consultarSaldoDiario
} from './services/api';

import type {
  Lancamento,
  LancamentoRequest,
  SaldoDiario,
  TipoLancamento
} from './services/api';

import './App.css';

/**
 * Retorna a data atual no fuso horário local.
 */
function dataAtual(): string {
  const agora = new Date();
  const ano = agora.getFullYear();
  const mes = String(agora.getMonth() + 1).padStart(2, '0');
  const dia = String(agora.getDate()).padStart(2, '0');

  return `${ano}-${mes}-${dia}`;
}

/**
 * Formata valores monetários em reais.
 */
function formatarValor(valor: number): string {
  return valor.toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  });
}

/**
 * Formata datas para apresentação na interface.
 */
function formatarData(data: string): string {
  return data.split('-').reverse().join('/');
}

/**
 * Interface de controle dos lançamentos financeiros
 * e consulta do saldo consolidado diário.
 */
function App() {

  const [tipo, setTipo] = useState<TipoLancamento>('CREDITO');
  const [valor, setValor] = useState('');
  const [descricao, setDescricao] = useState('');
  const [dataLancamento, setDataLancamento] = useState(dataAtual);

  const [dataConsulta, setDataConsulta] = useState(dataAtual);
  const [lancamentos, setLancamentos] = useState<Lancamento[]>([]);
  const [saldo, setSaldo] = useState<SaldoDiario | null>(null);

  const [mensagem, setMensagem] = useState('');
  const [erroOperacao, setErroOperacao] = useState('');
  const [erroLancamentos, setErroLancamentos] = useState('');
  const [erroSaldo, setErroSaldo] = useState('');

  const [processando, setProcessando] = useState(false);
  const [atualizacaoLancamentos, setAtualizacaoLancamentos] = useState(0);
  const [atualizacaoSaldo, setAtualizacaoSaldo] = useState(0);

  const tentativaCadastro = useRef<{
    payload: string;
    chave: string;
  } | null>(null);

  // Consulta os lançamentos de forma independente.
  useEffect(() => {
    let ativo = true;

    consultarLancamentos()
        .then(resultado => {
          if (ativo) {
            setLancamentos(resultado);
            setErroLancamentos('');
          }
        })
        .catch(() => {
          if (ativo) {
            setErroLancamentos(
                'Não foi possível consultar os lançamentos.'
            );
          }
        });

    return () => {
      ativo = false;
    };

  }, [atualizacaoLancamentos]);

  // Consulta o saldo sem bloquear as operações de lançamento.
  useEffect(() => {
    if (!dataConsulta) {
      return;
    }

    let ativo = true;

    consultarSaldoDiario(dataConsulta)
        .then(resultado => {
          if (ativo) {
            setSaldo(resultado);
            setErroSaldo('');
          }
        })
        .catch(() => {
          if (ativo) {
            setSaldo(null);
            setErroSaldo(
                'Serviço de consolidação indisponível.'
            );
          }
        });

    return () => {
      ativo = false;
    };

  }, [dataConsulta, atualizacaoSaldo]);

  /**
   * Registra um lançamento financeiro, reutilizando
   * a chave de idempotência em caso de reenvio.
   */
  async function cadastrar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();

    if (processando) {
      return;
    }

    setMensagem('');
    setErroOperacao('');

    const request: LancamentoRequest = {
      tipo,
      valor: Number(valor),
      descricao,
      dataLancamento
    };

    if (!Number.isFinite(request.valor) || request.valor <= 0) {
      setErroOperacao('Informe um valor válido.');
      return;
    }

    const payload = JSON.stringify(request);

    if (tentativaCadastro.current?.payload !== payload) {
      tentativaCadastro.current = {
        payload,
        chave: crypto.randomUUID()
      };
    }

    setProcessando(true);

    try {
      await cadastrarLancamento(
          request,
          tentativaCadastro.current.chave
      );

      tentativaCadastro.current = null;

      setValor('');
      setDescricao('');
      setMensagem('Lançamento registrado com sucesso.');

      setAtualizacaoLancamentos(anterior => anterior + 1);

    } catch (erro) {
      setErroOperacao(
          erro instanceof Error
              ? erro.message
              : 'Falha ao registrar lançamento.'
      );

    } finally {
      setProcessando(false);
    }
  }

  /**
   * Solicita a compensação de um lançamento,
   * preservando o registro financeiro original.
   */
  async function compensar(idLancamento: string) {

    if (processando) {
      return;
    }

    if (!window.confirm('Confirma a compensação deste lançamento?')) {
      return;
    }

    setProcessando(true);
    setMensagem('');
    setErroOperacao('');

    try {
      await compensarLancamento(
          idLancamento,
          `compensacao-${idLancamento}`
      );

      setMensagem('Compensação registrada com sucesso.');

      setAtualizacaoLancamentos(anterior => anterior + 1);

    } catch (erro) {
      setErroOperacao(
          erro instanceof Error
              ? erro.message
              : 'Falha ao compensar lançamento.'
      );

    } finally {
      setProcessando(false);
    }
  }

  // Identifica os lançamentos que já foram compensados.
  const compensados = new Set(
      lancamentos
          .map(lancamento => lancamento.idLancamentoCompensado)
          .filter(id => id !== null)
  );

  const lancamentosOrdenados = [...lancamentos].sort(
      (a, b) => b.dataCriacao.localeCompare(a.dataCriacao)
  );

  const saldoSelecionado =
      saldo?.dataLancamento === dataConsulta ? saldo : null;

  return (
      <main className="container">

        <header className="cabecalho">
          <h1>Controle de Fluxo de Caixa</h1>
          <p>Gestão de lançamentos e consolidação financeira diária</p>
        </header>

        <section className="painel">

          <h2>Novo lançamento</h2>

          <form onSubmit={cadastrar}>

            <fieldset disabled={processando} className="formulario">

              <label>
                Tipo
                <select
                    value={tipo}
                    onChange={e =>
                        setTipo(e.target.value as TipoLancamento)
                    }
                >
                  <option value="CREDITO">Crédito</option>
                  <option value="DEBITO">Débito</option>
                </select>
              </label>

              <label>
                Valor (R$)
                <input
                    type="number"
                    min="0.01"
                    max="999999999999.99"
                    step="0.01"
                    value={valor}
                    onChange={e => setValor(e.target.value)}
                    required
                />
              </label>

              <label>
                Data
                <input
                    type="date"
                    value={dataLancamento}
                    onChange={e =>
                        setDataLancamento(e.target.value)
                    }
                    required
                />
              </label>

              <label>
                Descrição
                <input
                    type="text"
                    maxLength={255}
                    value={descricao}
                    onChange={e => setDescricao(e.target.value)}
                />
              </label>

              <button type="submit">
                {processando ? 'Processando...' : 'Registrar'}
              </button>

            </fieldset>

          </form>

          {mensagem && (
              <p className="sucesso" role="status">{mensagem}</p>
          )}

          {erroOperacao && (
              <p className="erro" role="alert">{erroOperacao}</p>
          )}

        </section>

        <section className="painel">

          <h2>Consolidação diária</h2>

          <div className="filtros">

            <label>
              Data de consulta
              <input
                  type="date"
                  value={dataConsulta}
                  onChange={e => {
                    setSaldo(null);
                    setErroSaldo('');
                    setDataConsulta(e.target.value);
                  }}
              />
            </label>

            <button
                disabled={!dataConsulta}
                onClick={() =>
                    setAtualizacaoSaldo(anterior => anterior + 1)
                }
            >
              Atualizar saldo
            </button>

          </div>

          {erroSaldo && (
              <p className="erro" role="alert">{erroSaldo}</p>
          )}

          {saldoSelecionado && (

              <div className="indicadores">

                <div className="indicador credito">
                  <span>Total de créditos</span>
                  <strong>
                    {formatarValor(saldoSelecionado.totalCreditos)}
                  </strong>
                </div>

                <div className="indicador debito">
                  <span>Total de débitos</span>
                  <strong>
                    {formatarValor(saldoSelecionado.totalDebitos)}
                  </strong>
                </div>

                <div className="indicador saldo">
                  <span>Saldo diário</span>
                  <strong>
                    {formatarValor(saldoSelecionado.saldo)}
                  </strong>
                </div>

              </div>

          )}

          <p className="observacao">
            O saldo é atualizado de forma assíncrona e pode
            apresentar um pequeno atraso após os lançamentos.
          </p>

        </section>

        <section className="painel">

          <h2>Lançamentos registrados</h2>

          <button
              onClick={() =>
                  setAtualizacaoLancamentos(anterior => anterior + 1)
              }
          >
            Atualizar lançamentos
          </button>

          {erroLancamentos && (
              <p className="erro" role="alert">{erroLancamentos}</p>
          )}

          <div className="tabela-container">

            <table>

              <thead>
              <tr>
                <th>Data</th>
                <th>Tipo</th>
                <th>Descrição</th>
                <th>Valor</th>
                <th>Situação</th>
                <th>Ação</th>
              </tr>
              </thead>

              <tbody>

              {lancamentosOrdenados.map(lancamento => (

                  <tr key={lancamento.idLancamento}>

                    <td>
                      {formatarData(lancamento.dataLancamento)}
                    </td>

                    <td>
                      {lancamento.tipo === 'CREDITO'
                          ? 'Crédito'
                          : 'Débito'}
                    </td>

                    <td>{lancamento.descricao || '-'}</td>

                    <td>
                      {formatarValor(lancamento.valor)}
                    </td>

                    <td>
                      {lancamento.idLancamentoCompensado
                          ? 'Compensação'
                          : compensados.has(lancamento.idLancamento)
                              ? 'Compensado'
                              : 'Registrado'}
                    </td>

                    <td>
                      {!lancamento.idLancamentoCompensado &&
                          !compensados.has(lancamento.idLancamento) && (

                              <button
                                  className="botao-compensar"
                                  disabled={processando}
                                  onClick={() =>
                                      compensar(lancamento.idLancamento)
                                  }
                              >
                                Compensar
                              </button>

                          )}
                    </td>

                  </tr>

              ))}

              </tbody>

            </table>

          </div>

          {!erroLancamentos && lancamentos.length === 0 && (
              <p>Nenhum lançamento exibido.</p>
          )}

        </section>

      </main>
  );
}

export default App;