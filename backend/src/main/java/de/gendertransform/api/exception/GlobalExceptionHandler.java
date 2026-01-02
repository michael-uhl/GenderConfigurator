package de.gendertransform.api.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;

import java.util.List;

/**
 * Global exception handler for the Gender Transform API.
 *
 * Handles different types of exceptions and converts them to appropriate
 * HTTP responses with error messages in German.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles validation errors from request DTOs (WebFlux).
     *
     * @param ex the validation exception
     * @return ResponseEntity with validation error details
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponse> handleValidation(WebExchangeBindException ex) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .toList();

        log.warn("Validation error: {}", errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("Validierungsfehler", errors));
    }

    /**
     * Handles validation errors from request DTOs (MVC fallback).
     *
     * @param ex the validation exception
     * @return ResponseEntity with validation error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationMvc(MethodArgumentNotValidException ex) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .toList();

        log.warn("Validation error (MVC): {}", errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("Validierungsfehler", errors));
    }

    /**
     * Handles transformation-specific exceptions.
     *
     * @param ex the transformation exception
     * @return ResponseEntity with appropriate HTTP status and error message
     */
    @ExceptionHandler(TransformException.class)
    public ResponseEntity<ErrorResponse> handleTransformException(TransformException ex) {
        log.error("Transform error: {}", ex.getMessage(), ex);

        return switch (ex.getErrorCode()) {
            case RATE_LIMIT_EXCEEDED -> ResponseEntity.status(429)
                .body(new ErrorResponse("Rate limit erreicht", List.of()));
            case TIMEOUT -> ResponseEntity.status(504)
                .body(new ErrorResponse("Zeitüberschreitung", List.of()));
            case INVALID_MODE -> ResponseEntity.badRequest()
                .body(new ErrorResponse(ex.getMessage(), List.of()));
            case AI_SERVICE_ERROR, CACHE_ERROR -> ResponseEntity.internalServerError()
                .body(new ErrorResponse(ex.getMessage(), List.of()));
        };
    }

    /**
     * Handles all other unexpected exceptions.
     *
     * @param ex the exception
     * @return ResponseEntity with generic error message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.internalServerError()
            .body(new ErrorResponse("Ein unerwarteter Fehler ist aufgetreten", List.of()));
    }
}

/**
 * Error response DTO sent to clients.
 *
 * @param message the main error message
 * @param details list of detailed error information (e.g., validation errors)
 */
record ErrorResponse(String message, List<String> details) {}
