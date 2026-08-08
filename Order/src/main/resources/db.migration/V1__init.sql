CREATE TABLE tb_user (
    id          INTEGER PRIMARY KEY,
    nome        VARCHAR(255) NOT NULL,
    cpf         VARCHAR(20) NOT NULL,
    email       VARCHAR(255) NOT NULL,
    senha       VARCHAR(255) NOT NULL,
    saldo       FLOAT NOT NULL,
    tipo        VARCHAR(20) NOT NULL,

);

CREATE INDEX idx_tb_user_email ON tb_user (email);
CREATE INDEX idx_tb_user_cpf ON tb_user (cpf);

CREATE TABLE tb_outbox (
    event_id     UUID PRIMARY KEY,
    event_type   VARCHAR(100) NOT NULL,
    topic        VARCHAR(255) NOT NULL,
    payload      TEXT NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL,
    processed    BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_tb_outbox_unprocessed ON tb_outbox (processed, created_at) WHERE NOT processed;
