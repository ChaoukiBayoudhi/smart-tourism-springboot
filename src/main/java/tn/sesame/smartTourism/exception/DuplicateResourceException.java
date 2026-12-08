package tn.sesame.smartTourism.exception;

/**
 * Thrown when creating something that already exists (unique email, etc.).
 * Mapped to HTTP 409 Conflict by {@link GlobalExceptionHandler}.
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
