package com.webster.store.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class AuthResponse {
    private UUID contactId;
    private String email;
    private String accessToken;
    private String refreshToken;
}
