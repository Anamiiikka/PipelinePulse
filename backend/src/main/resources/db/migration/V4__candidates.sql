CREATE TABLE candidates (
    id               BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT       NOT NULL UNIQUE,
    phone            VARCHAR(20)  NOT NULL,
    experience_years INT          NOT NULL,
    resume_link      VARCHAR(500) NOT NULL,
    created_at       DATETIME(6)  NOT NULL,
    CONSTRAINT fk_candidates_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE candidate_skills (
    candidate_id BIGINT NOT NULL,
    skill_id     BIGINT NOT NULL,
    CONSTRAINT pk_candidate_skills PRIMARY KEY (candidate_id, skill_id),
    CONSTRAINT fk_candidate_skills_candidate FOREIGN KEY (candidate_id) REFERENCES candidates (id),
    CONSTRAINT fk_candidate_skills_skill FOREIGN KEY (skill_id) REFERENCES skills (id)
);
