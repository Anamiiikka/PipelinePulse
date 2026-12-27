CREATE TABLE interviews (
    id             BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT        NOT NULL,
    round          VARCHAR(100)  NOT NULL,
    scheduled_at   DATETIME(6)   NOT NULL,
    ends_at        DATETIME(6)   NOT NULL,
    mode           VARCHAR(20)   NOT NULL,
    meeting_place  VARCHAR(500)  NULL,
    interviewer_id BIGINT        NOT NULL,
    status         VARCHAR(20)   NOT NULL,
    rating         INT           NULL,
    recommendation VARCHAR(20)   NULL,
    comments       VARCHAR(2000) NULL,
    CONSTRAINT fk_interviews_application FOREIGN KEY (application_id) REFERENCES applications (id),
    CONSTRAINT fk_interviews_interviewer FOREIGN KEY (interviewer_id) REFERENCES users (id),
    INDEX idx_interviews_status (status, ends_at),
    INDEX idx_interviews_interviewer (interviewer_id, scheduled_at)
);
