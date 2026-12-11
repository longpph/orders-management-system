package com.example.oms.dto;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiErrorResponse(
        int status,
        String message,
        Map<String, String> fieldErrors,
        OffsetDateTime timestamp
) {
}
