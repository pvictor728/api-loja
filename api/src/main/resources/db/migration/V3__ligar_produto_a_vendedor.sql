-- Aceita nulo por causa dos produtos já cadastrados.
ALTER TABLE produto ADD COLUMN vendedor_id BIGINT REFERENCES vendedor (id);

CREATE INDEX idx_produto_vendedor ON produto (vendedor_id);
