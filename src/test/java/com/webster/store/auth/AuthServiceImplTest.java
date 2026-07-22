package com.webster.store.auth;

import com.webster.store.auth.dto.AuthResponse;
import com.webster.store.auth.dto.LoginRequest;
import com.webster.store.auth.dto.RegisterRequest;
import com.webster.store.contact.Contact;
import com.webster.store.contact.ContactRepository;
import com.webster.store.contact.Gender;
import com.webster.store.common.exception.BadRequestException;
import com.webster.store.common.exception.DuplicateResourceException;
import com.webster.store.common.exception.ResourceNotFoundException;
import com.webster.store.auth.security.JwtProvider;
import com.webster.store.auth.security.TokenStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private ContactRepository contactRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private TokenStore tokenStore;

    @InjectMocks
    private AuthServiceImpl authService;

    private Contact contact;
    private UUID contactId;
    private String email;

    @BeforeEach
    void setUp() {
        contactId = UUID.randomUUID();
        email = "test@example.com";
        contact = new Contact();
        contact.setId(contactId);
        contact.setFirstname("John");
        contact.setLastname("Doe");
        contact.setEmail(email);
        contact.setPassword("encodedPassword");
    }

    @Test
    void register_Success() {
        RegisterRequest request = new RegisterRequest();
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setEmail(email);
        request.setPassword("Password123!");
        request.setDob(LocalDate.of(1990, 1, 1));
        request.setGender(Gender.MALE);

        when(contactRepository.existsByEmail(email)).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");
        when(contactRepository.save(any(Contact.class))).thenReturn(contact);
        when(jwtProvider.generateAccessToken(eq(contactId), eq(email))).thenReturn("accessToken");
        when(jwtProvider.generateRefreshToken(eq(contactId), eq(email))).thenReturn("refreshToken");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals(contactId, response.getContactId());
        assertEquals(email, response.getEmail());
        assertEquals("accessToken", response.getAccessToken());
        assertEquals("refreshToken", response.getRefreshToken());

        verify(tokenStore).storeTokens(contactId, "accessToken", "refreshToken");
    }

    @Test
    void register_DuplicateEmail_ThrowsException() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail(email);

        when(contactRepository.existsByEmail(email)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(contactRepository, never()).save(any(Contact.class));
    }

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword("Password123!");

        when(contactRepository.findByEmail(email)).thenReturn(Optional.of(contact));
        when(passwordEncoder.matches(request.getPassword(), contact.getPassword())).thenReturn(true);
        when(jwtProvider.generateAccessToken(eq(contactId), eq(email))).thenReturn("accessToken");
        when(jwtProvider.generateRefreshToken(eq(contactId), eq(email))).thenReturn("refreshToken");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals(contactId, response.getContactId());
        assertEquals("accessToken", response.getAccessToken());
        assertEquals("refreshToken", response.getRefreshToken());

        verify(tokenStore).storeTokens(contactId, "accessToken", "refreshToken");
    }

    @Test
    void login_InvalidEmail_ThrowsException() {
        LoginRequest request = new LoginRequest();
        request.setEmail("wrong@example.com");
        request.setPassword("Password123!");

        when(contactRepository.findByEmail("wrong@example.com")).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }

    @Test
    void login_InvalidPassword_ThrowsException() {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword("wrongPassword");

        when(contactRepository.findByEmail(email)).thenReturn(Optional.of(contact));
        when(passwordEncoder.matches("wrongPassword", contact.getPassword())).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }

    @Test
    void refresh_Success() {
        String token = "validRefreshToken";
        when(jwtProvider.isValid(token)).thenReturn(true);
        when(jwtProvider.getTokenType(token)).thenReturn("refresh");
        when(jwtProvider.getSubject(token)).thenReturn(contactId.toString());
        when(tokenStore.isRefreshTokenActive(contactId, token)).thenReturn(true);
        when(contactRepository.findById(contactId)).thenReturn(Optional.of(contact));
        when(jwtProvider.generateAccessToken(eq(contactId), eq(email))).thenReturn("newAccessToken");
        when(jwtProvider.generateRefreshToken(eq(contactId), eq(email))).thenReturn("newRefreshToken");

        AuthResponse response = authService.refresh(token);

        assertNotNull(response);
        assertEquals("newAccessToken", response.getAccessToken());
        assertEquals("newRefreshToken", response.getRefreshToken());
    }

    @Test
    void refresh_InvalidToken_ThrowsException() {
        String token = "invalidToken";
        when(jwtProvider.isValid(token)).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.refresh(token));
    }

    @Test
    void refresh_WrongTokenType_ThrowsException() {
        String token = "accessTokenInstead";
        when(jwtProvider.isValid(token)).thenReturn(true);
        when(jwtProvider.getTokenType(token)).thenReturn("access");

        assertThrows(BadRequestException.class, () -> authService.refresh(token));
    }

    @Test
    void refresh_RevokedToken_ThrowsException() {
        String token = "revokedToken";
        when(jwtProvider.isValid(token)).thenReturn(true);
        when(jwtProvider.getTokenType(token)).thenReturn("refresh");
        when(jwtProvider.getSubject(token)).thenReturn(contactId.toString());
        when(tokenStore.isRefreshTokenActive(contactId, token)).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.refresh(token));
    }

    @Test
    void logout_Success() {
        authService.logout(contactId);
        verify(tokenStore).revokeTokens(contactId);
    }
}
