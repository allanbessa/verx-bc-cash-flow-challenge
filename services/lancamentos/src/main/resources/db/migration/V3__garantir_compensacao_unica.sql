ALTER TABLE lancamento
ADD CONSTRAINT uk_lancamento_compensado
UNIQUE (id_lancamento_compensado);