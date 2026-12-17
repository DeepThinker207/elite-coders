package com.elite.common.response;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {

    public ErrorResponse(int status, String error, String message, String path, Map<String, String> fieldErrors) {
        this(Instant.now(), status, error, message, path, fieldErrors);
    }

    public ErrorResponse {
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        if (status < 400 || status > 599) {
            throw new IllegalArgumentException("status must be an HTTP error status");
        }
        error = Objects.requireNonNull(error, "error must not be null");
        message = Objects.requireNonNull(message, "message must not be null");
        path = Objects.requireNonNull(path, "path must not be null");
        fieldErrors = fieldErrors == null ? Map.of() : Map.copyOf(fieldErrors);
    }
}
