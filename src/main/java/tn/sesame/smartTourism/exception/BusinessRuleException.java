package tn.sesame.smartTourism.exception;

/**
 * Thrown when the request is syntactically fine but breaks a domain rule
 * (for example cancelling an already completed booking).
 * Mapped to HTTP 422 by {@link GlobalExceptionHandler}.
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
