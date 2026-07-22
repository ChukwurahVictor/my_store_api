package com.webster.store.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateItemRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String sku;
    @NotBlank
    private String type;
    @NotNull @Positive
    private BigDecimal unitPrice;
    @NotBlank
    private String unit;
}
