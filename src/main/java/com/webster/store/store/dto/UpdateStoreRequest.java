package com.webster.store.store.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class UpdateStoreRequest {
    @Size(max = 255)
    private String name;
    private String address;
    private UUID parentStoreId;
    private String currencyCode;
}
