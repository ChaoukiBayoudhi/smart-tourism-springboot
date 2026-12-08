package tn.sesame.smartTourism.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Turns exceptions into consistent JSON error bodies (RFC 9457 Problem Details).
 *
 * <p>Instead of leaking stack traces or returning empty 500 pages, every handled
 * error becomes a small structured document with {@code title}, {@code status},
 * {@code detail}, a documentation {@code type} URI, and a timestamp.
 *
 * <p>{@code @RestControllerAdvice} means these handlers apply to all REST controllers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Unknown id / missing row → HTTP 404. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        detail.setTitle("Resource Not Found");
        detail.setType(URI.create("https://smarttourism.sesame.tn/problems/not-found"));
        detail.setProperty("timestamp", Instant.now().toString());
        return detail;
    }

    /** Unique constraint / duplicate business key → HTTP 409 Conflict. */
    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail handleDuplicate(DuplicateResourceException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        detail.setTitle("Duplicate Resource");
        detail.setType(URI.create("https://smarttourism.sesame.tn/problems/conflict"));
        detail.setProperty("timestamp", Instant.now().toString());
        return detail;
    }

    /** Domain rule failed (for example invalid booking state) → HTTP 422. */
    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail handleBusiness(BusinessRuleException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        detail.setTitle("Business Rule Violation");
        detail.setType(URI.create("https://smarttourism.sesame.tn/problems/business-rule"));
        detail.setProperty("timestamp", Instant.now().toString());
        return detail;
    }

    /**
     * {@code @Valid} on a request body failed → HTTP 400 with field messages joined
     * into one readable detail string.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, errors);
        detail.setTitle("Validation Failed");
        detail.setType(URI.create("https://smarttourism.sesame.tn/problems/validation"));
        detail.setProperty("timestamp", Instant.now().toString());
        return detail;
    }

    /** Constraint checks outside bean validation (for example path/query) → 400. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraint(ConstraintViolationException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        detail.setTitle("Constraint Violation");
        detail.setType(URI.create("https://smarttourism.sesame.tn/problems/constraint"));
        detail.setProperty("timestamp", Instant.now().toString());
        return detail;
    }

    /**
     * Authenticated but not allowed (role / ownership) → 403.
     * Note: filter-chain denials may also be handled earlier in {@code SecurityConfig}.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Access is denied");
        detail.setTitle("Forbidden");
        detail.setType(URI.create("https://smarttourism.sesame.tn/problems/forbidden"));
        detail.setProperty("timestamp", Instant.now().toString());
        return detail;
    }

    /** Missing or invalid credentials → 401. */
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuth(AuthenticationException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Authentication required");
        detail.setTitle("Unauthorized");
        detail.setType(URI.create("https://smarttourism.sesame.tn/problems/unauthorized"));
        detail.setProperty("timestamp", Instant.now().toString());
        return detail;
    }

    /**
     * Last-resort catch-all. We return a generic message on purpose so we do not
     * leak internal exception text to clients.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred"
        );
        detail.setTitle("Internal Server Error");
        detail.setType(URI.create("https://smarttourism.sesame.tn/problems/internal"));
        detail.setProperty("timestamp", Instant.now().toString());
        return detail;
    }
}
