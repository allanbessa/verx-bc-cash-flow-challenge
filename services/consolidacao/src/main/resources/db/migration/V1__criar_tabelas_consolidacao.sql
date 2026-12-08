CREATE TABLE saldo_diario (
    data_lancamento DATE PRIMARY KEY,
    total_creditos NUMERIC(24,2) NOT NULL DEFAULT 0,
    total_debitos NUMERIC(24,2) NOT NULL DEFAULT 0,
    data_atualizacao TIMESTAMPTZ NOT NULL,
    versao BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT ck_saldo_diario_creditos
        CHECK (total_creditos >= 0),

    CONSTRAINT ck_saldo_diario_debitos
        CHECK (total_debitos >= 0)
);

CREATE TABLE evento_processado (
    id_evento UUID PRIMARY KEY,
    id_lancamento UUID NOT NULL,
    data_processamento TIMESTAMPTZ NOT NULL
);