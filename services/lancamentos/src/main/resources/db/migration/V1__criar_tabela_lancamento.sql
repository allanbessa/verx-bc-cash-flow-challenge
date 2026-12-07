CREATE TABLE lancamento (
    id_lancamento UUID PRIMARY KEY,
    tipo VARCHAR(10) NOT NULL,
    valor NUMERIC(19,2) NOT NULL,
    descricao VARCHAR(255),
    data_lancamento DATE NOT NULL,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_lancamento_compensado UUID REFERENCES lancamento(id_lancamento),

    CONSTRAINT ck_lancamento_tipo
        CHECK (tipo IN ('DEBITO', 'CREDITO')),

    CONSTRAINT ck_lancamento_valor
        CHECK (valor > 0)
);