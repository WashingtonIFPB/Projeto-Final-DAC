-- Esquema versionado pelo Flyway (m7). Roda automaticamente na subida do Manager.

CREATE TABLE cliente (
    id         BIGSERIAL    PRIMARY KEY,
    nome       VARCHAR(150) NOT NULL,
    email      VARCHAR(150) NOT NULL,
    cpf        VARCHAR(11)  NOT NULL UNIQUE,
    criado_em  TIMESTAMP    NOT NULL DEFAULT now()
);

-- Já preparada para I2/I3 (f2, f4): status segue o enunciado.
CREATE TABLE cobranca (
    id             BIGSERIAL     PRIMARY KEY,
    cliente_id     BIGINT        NOT NULL REFERENCES cliente (id),
    valor          NUMERIC(12,2) NOT NULL CHECK (valor > 0),
    descricao      VARCHAR(255),
    vencimento     DATE          NOT NULL,
    status         VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                   CHECK (status IN ('PENDING', 'REGISTERED', 'CANCELED', 'PAID')),
    asaas_id       VARCHAR(60),
    criado_em      TIMESTAMP     NOT NULL DEFAULT now(),
    atualizado_em  TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE INDEX idx_cobranca_cliente ON cobranca (cliente_id);
CREATE INDEX idx_cobranca_status  ON cobranca (status);
