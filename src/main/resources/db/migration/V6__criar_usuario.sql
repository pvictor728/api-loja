CREATE TABLE usuario (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email        VARCHAR(254) NOT NULL UNIQUE CHECK (email = lower(email)),
    senha_hash   VARCHAR(100) NOT NULL,
    papel        VARCHAR(10)  NOT NULL CHECK (papel IN ('ADMIN', 'COMPRADOR')),
    comprador_id BIGINT UNIQUE REFERENCES comprador (id),
    CHECK ((papel = 'COMPRADOR') = (comprador_id IS NOT NULL))
);
