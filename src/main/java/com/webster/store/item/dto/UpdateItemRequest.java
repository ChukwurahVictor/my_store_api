package com.webster.store.item.dto;

import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateItemRequest {
    private String name;
    @Positive
    private BigDecimal unitPrice;
    private String unit;
}
