package com.labledger.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ApiError(LocalDateTime timestamp, int status, String error, String message, List<String> details) {
    public ApiError(int status, String error, String message) {
        this(LocalDateTime.now(), status, error, message, List.of());
    }
}
