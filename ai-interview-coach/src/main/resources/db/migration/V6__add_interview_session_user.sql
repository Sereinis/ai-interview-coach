ALTER TABLE interview_session
    ADD COLUMN user_id BIGINT;

ALTER TABLE interview_session
    ADD CONSTRAINT fk_interview_session_user
        FOREIGN KEY (user_id)
            REFERENCES app_user(id)
            ON DELETE CASCADE;

CREATE INDEX idx_interview_session_user_created
    ON interview_session(user_id, created_at DESC, id DESC);
