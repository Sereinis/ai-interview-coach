package com.realproject.aicoach.rag.exception;

public class RagException extends RuntimeException {
    private final RagErrorCode code;

    public RagException(RagErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public RagException(RagErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public RagErrorCode getCode() {
        return code;
    }
}
