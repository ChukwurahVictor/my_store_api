package com.webster.store.store.dto;

import com.webster.store.contact.dto.CreateContactRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateStoreRequest {
    @NotBlank
    @Size(max = 255)
    private String name;

    @NotBlank
    private String address;

    @NotBlank
    private String rcId;

    private UUID parentStoreId;

    private String currencyCode;

    private UUID ownerContactId;

    @Valid
    private CreateContactRequest newOwner;
}
