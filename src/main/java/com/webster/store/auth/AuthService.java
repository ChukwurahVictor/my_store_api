package com.webster.store.auth;

import com.webster.store.auth.dto.LoginRequest;
import com.webster.store.auth.dto.RegisterRequest;
import com.webster.store.auth.dto.AuthResponse;

import java.util.UUID;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(String refreshToken);
    void logout(UUID contactId);
}
