package com.realproject.aicoach.knowledge.exception;

import org.springframework.http.HttpStatus;

public class KnowledgeException extends RuntimeException {
    private final KnowledgeErrorCode code;
    private final HttpStatus status;

    public KnowledgeException(KnowledgeErrorCode code, HttpStatus status, String message) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public KnowledgeException(KnowledgeErrorCode code, HttpStatus status,
                              String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.status = status;
    }

    public KnowledgeErrorCode getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
