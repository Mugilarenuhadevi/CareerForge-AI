package com.mugila.ai_resume_screening_system.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Turns every exception into a small JSON body:
 *   { "status": 400, "error": "Bad Request", "message": "...", "timestamp": "..." }
 * The frontend reads the "message" field.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<Map<String, Object>> build(
            HttpStatusCode status,
            String message) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());

        HttpStatus resolved = HttpStatus.resolve(status.value());
        body.put("error", resolved != null ? resolved.getReasonPhrase() : "Error");

        body.put("message", message);
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(OllamaUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleOllama(
            OllamaUnavailableException ex) {
        log.warn("Ollama problem: {}", ex.getMessage());
        return build(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(
            AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN,
                "Access denied. You do not have permission for this action.");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthentication(
            AuthenticationException ex) {
        return build(HttpStatus.UNAUTHORIZED,
                "Authentication required. Please login again.");
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            NoSuchElementException ex) {
        return build(HttpStatus.NOT_FOUND, "Requested resource was not found.");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleUploadSize(
            MaxUploadSizeExceededException ex) {
        return build(HttpStatus.PAYLOAD_TOO_LARGE,
                "File is too large. Maximum allowed size is 10 MB.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleIntegrity(
            DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT,
                "This record already exists or conflicts with existing data.");
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<Map<String, Object>> handleBadInput(Exception ex) {
        return build(HttpStatus.BAD_REQUEST,
                "Invalid request. Please check the data you sent.");
    }

    /*
     * ResponseStatusException (used throughout the project) and Spring's
     * own MVC exceptions implement ErrorResponse and carry a status.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleAny(Exception ex) {

        if (ex instanceof ErrorResponse errorResponse) {

            String detail = errorResponse.getBody().getDetail();

            // ResponseStatusException#getReason() is the friendliest text
            if (ex instanceof org.springframework.web.server.ResponseStatusException rse
                    && rse.getReason() != null) {
                detail = rse.getReason();
            }

            return build(errorResponse.getStatusCode(),
                    detail != null ? detail : "Request failed.");
        }

        // Existing code throws plain RuntimeException("...") for validation
        // problems -> treat those (and IllegalArgument/State) as 400.
        if (ex.getClass() == RuntimeException.class
                || ex instanceof IllegalArgumentException
                || ex instanceof IllegalStateException) {

            log.warn("Request rejected: {}", ex.getMessage());
            return build(HttpStatus.BAD_REQUEST,
                    ex.getMessage() != null ? ex.getMessage() : "Request failed.");
        }

        log.error("Unexpected error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Unexpected server error. Please try again.");
    }
}
