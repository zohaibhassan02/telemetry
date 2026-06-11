package com.quantifeel.common;

import java.time.Instant;
import java.util.List;

/**
 * Consistent error envelope returned for every handled exception.
 * No raw stack traces ever cross the HTTP boundary.
 *
 * @param timestamp when the error occurred (UTC)
 * @param status    HTTP status code
 * @param error     short reason phrase
 * @param message   human-readable detail
 * @param path      request path that produced the error
 * @param fieldErrors per-field validation messages (empty unless a validation failure)
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldError> fieldErrors) {

    public record FieldError(String field, String message) {
    }

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(Instant.now(), status, error, message, path, List.of());
    }
}
