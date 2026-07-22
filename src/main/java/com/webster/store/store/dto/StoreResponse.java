package com.webster.store.store.dto;

import com.webster.store.store.Store;
import com.webster.store.store.StoreStatus;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class StoreResponse {
    private UUID id;
    private String name;
    private String address;
    private String rcId;
    private StoreStatus status;
    private String currencyCode;
    private UUID parentStoreId;
    private Instant createdAt;
    private Instant updatedAt;

    public static StoreResponse from(Store store) {
        StoreResponse r = new StoreResponse();
        r.setId(store.getId());
        r.setName(store.getName());
        r.setAddress(store.getAddress());
        r.setRcId(store.getRcId());
        r.setStatus(store.getStatus());
        r.setCurrencyCode(store.getCurrencyCode());
        r.setParentStoreId(store.getParent() != null ? store.getParent().getId() : null);
        r.setCreatedAt(store.getCreatedAt());
        r.setUpdatedAt(store.getUpdatedAt());
        return r;
    }
}
