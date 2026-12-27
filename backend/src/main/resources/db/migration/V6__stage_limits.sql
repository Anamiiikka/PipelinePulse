CREATE TABLE stage_limits (
    stage    VARCHAR(20) NOT NULL PRIMARY KEY,
    max_days INT         NOT NULL
);

INSERT INTO stage_limits (stage, max_days) VALUES
    ('SOURCED', 3),
    ('SCREENED', 3),
    ('SUBMITTED', 5),
    ('INTERVIEW', 5),
    ('OFFER', 3);
