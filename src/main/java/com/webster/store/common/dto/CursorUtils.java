package com.webster.store.common.dto;

import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

public final class CursorUtils {

    private static final String SEPARATOR = "|";

    private CursorUtils() {}

    public static String encode(Instant createdAt, UUID id) {
        String raw = createdAt.toString() + SEPARATOR + id.toString();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes());
    }

    public static DecodedCursor decode(String cursor) {
        String raw = new String(Base64.getUrlDecoder().decode(cursor));
        String[] parts = raw.split("\\|", 2);
        return new DecodedCursor(Instant.parse(parts[0]), UUID.fromString(parts[1]));
    }

    public record DecodedCursor(Instant createdAt, UUID id) {}
}
