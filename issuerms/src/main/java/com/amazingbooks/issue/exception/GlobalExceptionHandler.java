package com.amazingbooks.issue.exception;

import feign.FeignException;
import java.time.Instant;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String BOOKMS_UNAVAILABLE_MSG =
            "Book service is currently unavailable. Please try again later.";

    private boolean isNoInstanceForBookms(Throwable ex) {
        if (ex == null) return false;

        String msg = ex.getMessage();
        if (msg == null) msg = "";
        msg = msg.toLowerCase();

        // Common Spring Cloud / LoadBalancer messages
        return msg.contains("load balancer does not contain an instance")
                && msg.contains("bookms")
                || msg.contains("no instances available")
                && msg.contains("bookms")
                || msg.contains("no servers available")
                && msg.contains("bookms");
    }

    private String safeMessage(String msg) {
        if (msg == null) return "";
        return msg.isBlank() ? "" : msg;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .orElse("Validation failed");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(Instant.now(), 400, msg, req.getRequestURI())
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraint(ConstraintViolationException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(Instant.now(), 400, ex.getMessage(), req.getRequestURI())
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(ResponseStatusException ex, HttpServletRequest req) {

        // Normalize “no instance” reasons if they ever come through this path
        String reason = safeMessage(ex.getReason());
        if (reason.toLowerCase().contains("load balancer does not contain an instance")
                && reason.toLowerCase().contains("bookms")) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
                    new ApiError(Instant.now(), 503, BOOKMS_UNAVAILABLE_MSG, req.getRequestURI())
            );
        }

        return ResponseEntity.status(ex.getStatus()).body(
                new ApiError(
                        Instant.now(),
                        ex.getStatus().value(),
                        ex.getReason(),
                        req.getRequestURI()
                )
        );
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiError> handleFeign(FeignException ex, HttpServletRequest req) {

        // Default mapping
        int code = ex.status() > 0 ? ex.status() : 503;

        String msg = safeMessage(ex.contentUTF8());
        if (msg.isEmpty()) {
            msg = safeMessage(ex.getMessage());
        }

        // Normalize “no instance” LB failures to stable business-friendly message
        if (isNoInstanceForBookms(ex)) {
            code = 503;
            msg = BOOKMS_UNAVAILABLE_MSG;
        }

        return ResponseEntity.status(code).body(
                new ApiError(Instant.now(), code, msg, req.getRequestURI())
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> badRequest(IllegalArgumentException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(Instant.now(), 400, ex.getMessage(), req.getRequestURI())
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> conflict(IllegalStateException ex, HttpServletRequest req) {

        // IMPORTANT: normalize service-discovery “no instance” errors to 503
        if (isNoInstanceForBookms(ex)) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
                    new ApiError(Instant.now(), 503, BOOKMS_UNAVAILABLE_MSG, req.getRequestURI())
            );
        }

        // Keep existing behavior for all other IllegalStateExceptions
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(Instant.now(), 400, ex.getMessage(), req.getRequestURI())
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> internal(Exception ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ApiError(Instant.now(), 500, "Internal Server Error", req.getRequestURI())
        );
    }
}
