package com.webster.store.auth.security;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TokenStore {

    private static final String ACCESS_KEY_PREFIX = "auth:access:";
    private static final String REFRESH_KEY_PREFIX = "auth:refresh:";
    private static final String BLACKLIST_PREFIX = "auth:blacklist:";

    private final StringRedisTemplate redisTemplate;
    private final JwtProvider jwtProvider;

    /**
     * Store both access and refresh tokens for a contact.
     */
    public void storeTokens(UUID contactId, String accessToken, String refreshToken) {
        String contactKey = contactId.toString();

        redisTemplate.opsForValue().set(
                ACCESS_KEY_PREFIX + contactKey,
                accessToken,
                Duration.ofMillis(jwtProvider.getAccessTokenExpirationMs())
        );

        redisTemplate.opsForValue().set(
                REFRESH_KEY_PREFIX + contactKey,
                refreshToken,
                Duration.ofMillis(jwtProvider.getRefreshTokenExpirationMs())
        );
    }

    /**
     * Check if an access token is the currently active one (not rotated out or revoked).
     */
    public boolean isAccessTokenActive(UUID contactId, String token) {
        String stored = redisTemplate.opsForValue().get(ACCESS_KEY_PREFIX + contactId.toString());
        return token.equals(stored) && !isBlacklisted(token);
    }

    /**
     * Check if a refresh token is the currently active one.
     */
    public boolean isRefreshTokenActive(UUID contactId, String token) {
        String stored = redisTemplate.opsForValue().get(REFRESH_KEY_PREFIX + contactId.toString());
        return token.equals(stored) && !isBlacklisted(token);
    }

    /**
     * Revoke all tokens for a contact (logout).
     */
    public void revokeTokens(UUID contactId) {
        String contactKey = contactId.toString();

        String accessToken = redisTemplate.opsForValue().get(ACCESS_KEY_PREFIX + contactKey);
        String refreshToken = redisTemplate.opsForValue().get(REFRESH_KEY_PREFIX + contactKey);

        // Blacklist current tokens so in-flight requests are rejected
        if (accessToken != null) {
            redisTemplate.opsForValue().set(
                    BLACKLIST_PREFIX + accessToken,
                    "revoked",
                    Duration.ofMillis(jwtProvider.getAccessTokenExpirationMs())
            );
        }
        if (refreshToken != null) {
            redisTemplate.opsForValue().set(
                    BLACKLIST_PREFIX + refreshToken,
                    "revoked",
                    Duration.ofMillis(jwtProvider.getRefreshTokenExpirationMs())
            );
        }

        redisTemplate.delete(ACCESS_KEY_PREFIX + contactKey);
        redisTemplate.delete(REFRESH_KEY_PREFIX + contactKey);
    }

    private boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + token));
    }
}
