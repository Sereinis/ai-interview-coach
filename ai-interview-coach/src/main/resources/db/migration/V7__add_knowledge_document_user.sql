ALTER TABLE knowledge_document
    ADD COLUMN user_id BIGINT;

ALTER TABLE knowledge_document
    ADD CONSTRAINT fk_knowledge_document_user
        FOREIGN KEY (user_id)
            REFERENCES app_user(id)
            ON DELETE CASCADE;

CREATE INDEX idx_knowledge_document_user_created
    ON knowledge_document(user_id, created_at DESC, id DESC);
