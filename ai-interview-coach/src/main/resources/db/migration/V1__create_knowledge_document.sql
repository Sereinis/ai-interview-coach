CREATE TABLE knowledge_document (
                                    id BIGSERIAL PRIMARY KEY,
                                    title VARCHAR(200) NOT NULL,
                                    source_type VARCHAR(50) NOT NULL,
                                    file_name VARCHAR(255),
                                    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);