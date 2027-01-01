CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    client_id VARCHAR(100)
        COLLATE utf8mb4_bin NOT NULL,

    idempotency_key VARCHAR(100)
        COLLATE utf8mb4_bin NOT NULL,

    request_hash CHAR(64) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,

    created_at TIMESTAMP NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_client_idempotency
        UNIQUE (client_id, idempotency_key),

    CONSTRAINT chk_amount
        CHECK (amount > 0)
) DEFAULT CHARSET=utf8mb4;