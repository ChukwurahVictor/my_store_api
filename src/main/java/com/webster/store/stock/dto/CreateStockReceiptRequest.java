package com.webster.store.stock.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
public class CreateStockReceiptRequest {
    @NotBlank
    private String supplierName;
    @NotNull
    private UUID receivedById;
    private String notes;
    @NotNull
    private Instant receivedAt;
    @NotEmpty
    private List<StockReceiptItemRequest> items;

    @Data
    public static class StockReceiptItemRequest {
        @NotNull
        private UUID itemId;
        @NotNull
        private Integer quantity;
        @NotNull
        private java.math.BigDecimal costPrice;
    }
}
