package com.hospigo.common.web;

import java.time.OffsetDateTime;
import java.util.List;

public record ApiError(
        OffsetDateTime timestamp,
        String path,
        String code,
        String message,
        String requestId,
        List<FieldViolation> violations
) {
    public static ApiError of(String path, String code, String message, String requestId) {
        return new ApiError(OffsetDateTime.now(), path, code, message, requestId, List.of());
    }

    public record FieldViolation(String field, String message) {
    }
}
