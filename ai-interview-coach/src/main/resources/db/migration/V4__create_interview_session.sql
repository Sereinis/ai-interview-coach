CREATE TABLE interview_session (
    id BIGSERIAL PRIMARY KEY,
    topic VARCHAR(200) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    max_rounds INTEGER NOT NULL DEFAULT 5,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_interview_session_difficulty
        CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')),
    CONSTRAINT ck_interview_session_status
        CHECK (status IN ('IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT ck_interview_session_max_rounds
        CHECK (max_rounds BETWEEN 1 AND 10)
);

CREATE TABLE interview_round (
    id BIGSERIAL PRIMARY KEY,
    session_id BIGINT NOT NULL,
    round_number INTEGER NOT NULL,
    question_type VARCHAR(20) NOT NULL,
    question TEXT NOT NULL,
    target_point VARCHAR(500),
    reference_answer TEXT,
    answer TEXT,
    total_score INTEGER,
    accuracy_score INTEGER,
    completeness_score INTEGER,
    clarity_score INTEGER,
    strengths_json TEXT,
    missing_points_json TEXT,
    improvement_advice TEXT,
    answered_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_interview_round_session
        FOREIGN KEY (session_id)
            REFERENCES interview_session(id)
            ON DELETE CASCADE,
    CONSTRAINT uk_interview_round_number
        UNIQUE (session_id, round_number),
    CONSTRAINT ck_interview_round_number
        CHECK (round_number >= 1),
    CONSTRAINT ck_interview_round_question_type
        CHECK (question_type IN ('INITIAL', 'FOLLOW_UP')),
    CONSTRAINT ck_interview_round_total_score
        CHECK (total_score IS NULL OR total_score BETWEEN 0 AND 100),
    CONSTRAINT ck_interview_round_accuracy_score
        CHECK (accuracy_score IS NULL OR accuracy_score BETWEEN 0 AND 100),
    CONSTRAINT ck_interview_round_completeness_score
        CHECK (completeness_score IS NULL OR completeness_score BETWEEN 0 AND 100),
    CONSTRAINT ck_interview_round_clarity_score
        CHECK (clarity_score IS NULL OR clarity_score BETWEEN 0 AND 100)
);

CREATE INDEX idx_interview_round_session
    ON interview_round(session_id, round_number);

