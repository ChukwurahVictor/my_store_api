package com.webster.store.auth;

import com.webster.store.auth.dto.LoginRequest;
import com.webster.store.auth.dto.RegisterRequest;
import com.webster.store.auth.dto.AuthResponse;
import com.webster.store.contact.Contact;
import com.webster.store.common.exception.BadRequestException;
import com.webster.store.common.exception.DuplicateResourceException;
import com.webster.store.common.exception.ResourceNotFoundException;
import com.webster.store.contact.ContactRepository;
import com.webster.store.auth.security.JwtProvider;
import com.webster.store.auth.security.TokenStore;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final ContactRepository contactRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final TokenStore tokenStore;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (contactRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already registered");
        }

        Contact contact = new Contact();
        contact.setFirstname(request.getFirstname());
        contact.setMiddleName(request.getMiddleName());
        contact.setLastname(request.getLastname());
        contact.setEmail(request.getEmail());
        contact.setPassword(passwordEncoder.encode(request.getPassword()));
        contact.setDob(request.getDob());
        contact.setGender(request.getGender());

        contact = contactRepository.save(contact);

        return generateAndStoreTokens(contact);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Contact contact = contactRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), contact.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

        return generateAndStoreTokens(contact);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse refresh(String refreshToken) {
        if (!jwtProvider.isValid(refreshToken) || !"refresh".equals(jwtProvider.getTokenType(refreshToken))) {
            throw new BadRequestException("Invalid refresh token");
        }

        UUID contactId = UUID.fromString(jwtProvider.getSubject(refreshToken));

        if (!tokenStore.isRefreshTokenActive(contactId, refreshToken)) {
            throw new BadRequestException("Refresh token has been revoked");
        }

        Contact contact = contactRepository.findById(contactId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));

        return generateAndStoreTokens(contact);
    }

    @Override
    public void logout(UUID contactId) {
        tokenStore.revokeTokens(contactId);
    }

    private AuthResponse generateAndStoreTokens(Contact contact) {
        String accessToken = jwtProvider.generateAccessToken(contact.getId(), contact.getEmail());
        String refreshToken = jwtProvider.generateRefreshToken(contact.getId(), contact.getEmail());

        tokenStore.storeTokens(contact.getId(), accessToken, refreshToken);

        return new AuthResponse(contact.getId(), contact.getEmail(), accessToken, refreshToken);
    }
}
