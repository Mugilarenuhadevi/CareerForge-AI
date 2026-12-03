package com.mugila.ai_resume_screening_system.exception;

/**
 * Thrown when the local Ollama server cannot be reached or the
 * configured model is not installed. Mapped to HTTP 503.
 */
public class OllamaUnavailableException extends RuntimeException {

    public OllamaUnavailableException(String message) {
        super(message);
    }

    public OllamaUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
