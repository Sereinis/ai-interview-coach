package com.realproject.aicoach.common.exception;

import com.realproject.aicoach.common.response.ErrorResponse;
import com.realproject.aicoach.rag.exception.RagException;
import com.realproject.aicoach.knowledge.exception.KnowledgeException;
import com.realproject.aicoach.ai.interview.exception.InterviewException;
import com.realproject.aicoach.auth.exception.AuthException;
import org.springframework.http.ResponseEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ErrorResponse> handleAuthException(AuthException exception) {
        ErrorResponse response = new ErrorResponse(
                exception.getCode().name(), exception.getMessage(), Map.of());
        return ResponseEntity.status(exception.getStatus()).body(response);
    }

    @ExceptionHandler(InterviewException.class)
    public ResponseEntity<ErrorResponse> handleInterviewException(InterviewException exception) {
        ErrorResponse response = new ErrorResponse(
                exception.getCode().name(), exception.getMessage(), Map.of());
        return ResponseEntity.status(exception.getStatus()).body(response);
    }

    @ExceptionHandler(KnowledgeException.class)
    public ResponseEntity<ErrorResponse> handleKnowledgeException(KnowledgeException exception) {
        ErrorResponse response = new ErrorResponse(
                exception.getCode().name(), exception.getMessage(), Map.of());
        return ResponseEntity.status(exception.getStatus()).body(response);
    }

    @ExceptionHandler(RagException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleRagException(RagException exception) {
        return new ErrorResponse(exception.getCode().name(), exception.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidationException(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        return new ErrorResponse(
                CommonErrorCode.VALIDATION_ERROR.name(),
                "Request validation failed",
                fieldErrors
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleIllegalArgumentException(IllegalArgumentException exception) {
        return new ErrorResponse(
                CommonErrorCode.INVALID_ARGUMENT.name(),
                exception.getMessage(),
                Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleTypeMismatchException(MethodArgumentTypeMismatchException exception) {
        return new ErrorResponse(
                CommonErrorCode.INVALID_PARAMETER.name(),
                "Invalid parameter: " + exception.getName(),
                Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleUnreadableRequestBody(HttpMessageNotReadableException exception) {
        return new ErrorResponse(
                CommonErrorCode.INVALID_REQUEST_BODY.name(),
                "Request body is missing or malformed",
                Map.of());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleUnexpectedException(Exception exception) {
        log.error("Unhandled application exception", exception);
        return new ErrorResponse(
                CommonErrorCode.INTERNAL_ERROR.name(),
                "System error, please try again later",
                Map.of());
    }
}
