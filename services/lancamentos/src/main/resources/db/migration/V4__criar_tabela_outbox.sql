CREATE TABLE outbox_lancamento (
    id_evento UUID PRIMARY KEY,
    id_lancamento UUID NOT NULL REFERENCES lancamento(id_lancamento),
    tipo_evento VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
    tentativas INTEGER NOT NULL DEFAULT 0,
    data_criacao TIMESTAMPTZ NOT NULL,
    data_publicacao TIMESTAMPTZ,

    CONSTRAINT uk_outbox_lancamento UNIQUE (id_lancamento),

    CONSTRAINT ck_outbox_lancamento_status
        CHECK (status IN ('PENDENTE', 'PUBLICADO', 'FALHA')),

    CONSTRAINT ck_outbox_lancamento_tentativas
        CHECK (tentativas >= 0),

    CONSTRAINT ck_outbox_lancamento_publicacao
        CHECK (
            (status = 'PUBLICADO' AND data_publicacao IS NOT NULL)
            OR
            (status <> 'PUBLICADO' AND data_publicacao IS NULL)
        )
);

CREATE INDEX idx_outbox_lancamento_pendentes
ON outbox_lancamento (data_criacao, id_evento)
WHERE status IN ('PENDENTE', 'FALHA');