package de.gendertransform.api.exception;

/**
 * Custom exception for text transformation errors.
 *
 * This exception is thrown when errors occur during gender transformation
 * and includes an error code for specific error handling.
 */
public class TransformException extends RuntimeException {

    private final ErrorCode errorCode;

    /**
     * Creates a new TransformException with message and error code.
     *
     * @param message the error message
     * @param errorCode the specific error code
     */
    public TransformException(String message, ErrorCode errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Creates a new TransformException with message, error code, and cause.
     *
     * @param message the error message
     * @param errorCode the specific error code
     * @param cause the underlying cause
     */
    public TransformException(String message, ErrorCode errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * Gets the error code associated with this exception.
     *
     * @return the error code
     */
    public ErrorCode getErrorCode() {
        return errorCode;
    }

    /**
     * Error codes for transformation failures.
     */
    public enum ErrorCode {
        /** Error communicating with the AI service (OpenRouter) */
        AI_SERVICE_ERROR,

        /** API rate limit has been exceeded */
        RATE_LIMIT_EXCEEDED,

        /** Error accessing or storing in cache (Redis) */
        CACHE_ERROR,

        /** Invalid gender mode specified */
        INVALID_MODE,

        /** Request timeout occurred */
        TIMEOUT
    }
}
