CREATE EXTENSION IF NOT EXISTS vector;

ALTER TABLE knowledge_document_chunk
    ADD COLUMN embedding vector(1024);

CREATE INDEX idx_knowledge_document_chunk_embedding
    ON knowledge_document_chunk
    USING hnsw (embedding vector_cosine_ops);
