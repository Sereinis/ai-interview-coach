package com.realproject.aicoach.ai.interview.exception;

import org.springframework.http.HttpStatus;

public class InterviewException extends RuntimeException {

    private final InterviewErrorCode code;
    private final HttpStatus status;

    public InterviewException(InterviewErrorCode code, HttpStatus status, String message) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public InterviewException(InterviewErrorCode code, HttpStatus status,
                              String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.status = status;
    }

    public InterviewErrorCode getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
