CREATE TABLE stage_limits (
    stage    VARCHAR(20) NOT NULL,
    max_days INT         NOT NULL,
    CONSTRAINT pk_stage_limits PRIMARY KEY (stage)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

INSERT INTO stage_limits (stage, max_days) VALUES
    ('SOURCED', 3),
    ('SCREENED', 3),
    ('SUBMITTED', 5),
    ('INTERVIEW', 5),
    ('OFFER', 3);
