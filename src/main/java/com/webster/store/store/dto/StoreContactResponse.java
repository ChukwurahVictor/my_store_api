package com.webster.store.store.dto;

import com.webster.store.store.StoreContact;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class StoreContactResponse {
    private UUID id;
    private UUID storeId;
    private UUID contactId;
    private String firstname;
    private String lastname;
    private String email;
    private String role;
    private Instant createdAt;

    public static StoreContactResponse from(StoreContact sc) {
        return StoreContactResponse.builder()
                .id(sc.getId())
                .storeId(sc.getStore() != null ? sc.getStore().getId() : null)
                .contactId(sc.getContact() != null ? sc.getContact().getId() : null)
                .firstname(sc.getContact() != null ? sc.getContact().getFirstname() : null)
                .lastname(sc.getContact() != null ? sc.getContact().getLastname() : null)
                .email(sc.getContact() != null ? sc.getContact().getEmail() : null)
                .role(sc.getRole())
                .createdAt(sc.getCreatedAt())
                .build();
    }
}
