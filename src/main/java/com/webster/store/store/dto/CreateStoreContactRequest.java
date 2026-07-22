package com.webster.store.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateStoreContactRequest {
    @NotNull
    private UUID contactId;
    @NotBlank
    private String role;
}
