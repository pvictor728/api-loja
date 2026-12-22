CREATE TABLE compra (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    comprador_id      BIGINT         NOT NULL REFERENCES comprador (id),
    vendedor_id       BIGINT         NOT NULL REFERENCES vendedor (id),
    forma_pagamento   VARCHAR(10)    NOT NULL,
    status            VARCHAR(10)    NOT NULL,
    valor_produtos    NUMERIC(14, 2) NOT NULL,
    taxa              NUMERIC(14, 2) NOT NULL,
    total             NUMERIC(14, 2) NOT NULL,
    vencimento_boleto DATE,
    criada_em         TIMESTAMPTZ    NOT NULL
);

CREATE TABLE item_compra (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    compra_id      BIGINT         NOT NULL REFERENCES compra (id),
    produto_id     BIGINT         NOT NULL REFERENCES produto (id),
    quantidade     INTEGER        NOT NULL CHECK (quantidade > 0),
    -- Guarda o preço do dia: o do produto pode mudar depois.
    preco_unitario NUMERIC(12, 2) NOT NULL
);

CREATE INDEX idx_compra_comprador ON compra (comprador_id);
CREATE INDEX idx_compra_vendedor ON compra (vendedor_id);
CREATE INDEX idx_item_compra_compra ON item_compra (compra_id);
CREATE INDEX idx_item_compra_produto ON item_compra (produto_id);
