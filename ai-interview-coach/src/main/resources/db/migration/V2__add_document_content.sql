ALTER TABLE knowledge_document
    ADD COLUMN storage_path VARCHAR(500),
    ADD COLUMN content_hash VARCHAR(64);

CREATE TABLE knowledge_document_chunk (
                                          id BIGSERIAL PRIMARY KEY,
                                          document_id BIGINT NOT NULL,
                                          chunk_index INTEGER NOT NULL,
                                          content TEXT NOT NULL,
                                          token_count INTEGER,
                                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                          CONSTRAINT fk_document_chunk_document
                                              FOREIGN KEY (document_id)
                                                  REFERENCES knowledge_document(id)
                                                  ON DELETE CASCADE,
                                          CONSTRAINT uk_document_chunk_index
                                              UNIQUE (document_id, chunk_index)
);