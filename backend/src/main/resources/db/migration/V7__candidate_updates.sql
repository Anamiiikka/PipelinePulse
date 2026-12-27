CREATE TABLE candidate_updates (
    id             BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT       NOT NULL,
    type           VARCHAR(30)  NOT NULL,
    message        VARCHAR(500) NOT NULL,
    seen_at        DATETIME(6)  NULL,
    created_at     DATETIME(6)  NOT NULL,
    CONSTRAINT fk_candidate_updates_application FOREIGN KEY (application_id) REFERENCES applications (id),
    INDEX idx_candidate_updates_application (application_id, created_at)
);
