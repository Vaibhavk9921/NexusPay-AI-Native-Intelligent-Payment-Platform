CREATE TABLE customers (
    id          UUID         PRIMARY KEY,
    full_name   VARCHAR(150) NOT NULL,
    email       VARCHAR(254) NOT NULL UNIQUE,
    phone       VARCHAR(20),
    kyc_status  VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    version     BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT chk_customers_kyc CHECK (kyc_status IN ('PENDING', 'VERIFIED', 'REJECTED'))
);

CREATE TABLE accounts (
    id               UUID        PRIMARY KEY,
    customer_id      UUID        NOT NULL REFERENCES customers (id),
    account_number   VARCHAR(20) NOT NULL UNIQUE,
    payment_address  VARCHAR(60) NOT NULL UNIQUE,
    currency         CHAR(3)     NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    version          BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT chk_accounts_status CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    CONSTRAINT chk_accounts_address CHECK (payment_address ~ '^[a-z0-9._-]{3,30}@nexus$')
);

CREATE INDEX idx_accounts_customer_id ON accounts (customer_id);