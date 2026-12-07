ALTER TABLE lancamento
ADD COLUMN id_idempotencia VARCHAR(100);

ALTER TABLE lancamento
ADD CONSTRAINT uk_lancamento_idempotencia
UNIQUE (id_idempotencia);