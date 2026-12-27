CREATE TABLE revoked_tokens (
    token_id   VARCHAR(36) NOT NULL PRIMARY KEY,
    expires_at DATETIME(6) NOT NULL
);
