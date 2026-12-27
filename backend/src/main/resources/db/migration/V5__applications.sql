CREATE TABLE applications (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    candidate_id     BIGINT        NOT NULL,
    job_id           BIGINT        NOT NULL,
    current_stage    VARCHAR(20)   NOT NULL,
    stage_entered_at DATETIME(6)   NOT NULL,
    cover_note       VARCHAR(1000) NULL,
    created_at       DATETIME(6)   NOT NULL,
    CONSTRAINT pk_applications PRIMARY KEY (id),
    CONSTRAINT uk_applications_candidate_job UNIQUE (candidate_id, job_id),
    CONSTRAINT fk_applications_candidate FOREIGN KEY (candidate_id) REFERENCES candidates (id),
    CONSTRAINT fk_applications_job FOREIGN KEY (job_id) REFERENCES jobs (id),
    INDEX idx_applications_stage (current_stage, stage_entered_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE stage_history (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    application_id BIGINT       NOT NULL,
    from_stage     VARCHAR(20)  NULL,
    to_stage       VARCHAR(20)  NOT NULL,
    reason         VARCHAR(255) NOT NULL,
    changed_at     DATETIME(6)  NOT NULL,
    changed_by     BIGINT       NOT NULL,
    CONSTRAINT pk_stage_history PRIMARY KEY (id),
    CONSTRAINT fk_stage_history_application FOREIGN KEY (application_id) REFERENCES applications (id),
    CONSTRAINT fk_stage_history_changed_by FOREIGN KEY (changed_by) REFERENCES users (id),
    INDEX idx_stage_history_application (application_id, changed_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE activities (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    application_id BIGINT        NOT NULL,
    type           VARCHAR(20)   NOT NULL,
    text           VARCHAR(2000) NOT NULL,
    created_by     BIGINT        NOT NULL,
    created_at     DATETIME(6)   NOT NULL,
    CONSTRAINT pk_activities PRIMARY KEY (id),
    CONSTRAINT fk_activities_application FOREIGN KEY (application_id) REFERENCES applications (id),
    CONSTRAINT fk_activities_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    INDEX idx_activities_application (application_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
