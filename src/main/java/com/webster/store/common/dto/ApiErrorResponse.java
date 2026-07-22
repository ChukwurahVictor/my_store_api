package com.webster.store.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
public class ApiErrorResponse {
    private int status;
    private String message;
    private List<String> errors;
    private Instant timestamp;

    public ApiErrorResponse(int status, String message) {
        this(status, message, null, Instant.now());
    }
}
