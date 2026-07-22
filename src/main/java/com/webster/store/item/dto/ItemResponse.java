package com.webster.store.item.dto;

import com.webster.store.item.Item;
import com.webster.store.item.ItemStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
public class ItemResponse {
    private UUID id;
    private UUID storeId;
    private String name;
    private String sku;
    private String type;
    private BigDecimal unitPrice;
    private String unit;
    private ItemStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    public static ItemResponse from(Item item) {
        ItemResponse r = new ItemResponse();
        r.setId(item.getId());
        r.setStoreId(item.getStore().getId());
        r.setName(item.getName());
        r.setSku(item.getSku());
        r.setType(item.getType());
        r.setUnitPrice(item.getUnitPrice());
        r.setUnit(item.getUnit());
        r.setStatus(item.getStatus());
        r.setCreatedAt(item.getCreatedAt());
        r.setUpdatedAt(item.getUpdatedAt());
        return r;
    }
}
