export type TipoLancamento = 'DEBITO' | 'CREDITO';

export interface LancamentoRequest {
    tipo: TipoLancamento;
    valor: number;
    descricao: string;
    dataLancamento: string;
}

export interface Lancamento {
    idLancamento: string;
    tipo: TipoLancamento;
    valor: number;
    descricao: string | null;
    dataLancamento: string;
    dataCriacao: string;
    idLancamentoCompensado: string | null;
}

export interface SaldoDiario {
    dataLancamento: string;
    totalCreditos: number;
    totalDebitos: number;
    saldo: number;
    dataAtualizacao: string | null;
}

/**
 * Executa requisições HTTP e centraliza
 * o tratamento de erros das APIs.
 */
async function requisitar<T>(
    url: string,
    options?: RequestInit
): Promise<T> {

    const response = await fetch(url, options);

    if (!response.ok) {
        throw new Error(
            `Falha na operação (HTTP ${response.status}).`
        );
    }

    return response.json();
}

/**
 * Consulta os lançamentos financeiros.
 */
export function consultarLancamentos(): Promise<Lancamento[]> {

    return requisitar<Lancamento[]>('/lancamentos');
}

/**
 * Registra um lançamento com chave de idempotência.
 */
export function cadastrarLancamento(
    lancamento: LancamentoRequest,
    idIdempotencia: string
): Promise<Lancamento> {

    return requisitar<Lancamento>('/lancamentos', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Idempotency-Key': idIdempotencia
        },
        body: JSON.stringify(lancamento)
    });
}

/**
 * Anula o efeito financeiro de um lançamento
 * por meio de uma operação compensatória.
 */
export function compensarLancamento(
    idLancamento: string,
    idIdempotencia: string
): Promise<Lancamento> {

    return requisitar<Lancamento>(
        `/lancamentos/${idLancamento}/compensacao`,
        {
            method: 'POST',
            headers: {
                'Idempotency-Key': idIdempotencia
            }
        }
    );
}

/**
 * Consulta o saldo consolidado de uma data.
 */
export function consultarSaldoDiario(
    dataLancamento: string
): Promise<SaldoDiario> {

    return requisitar<SaldoDiario>(
        `/consolidacao/${dataLancamento}`
    );
}