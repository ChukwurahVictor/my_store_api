package com.webster.store.role.dto;

import com.webster.store.role.StoreRole;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class StoreRoleResponse {
    private UUID id;
    private String name;
    private String description;
    private UUID storeId;
    private boolean isSystemDefault;

    public static StoreRoleResponse from(StoreRole role) {
        return StoreRoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .storeId(role.getStore() != null ? role.getStore().getId() : null)
                .isSystemDefault(role.isSystemDefault())
                .build();
    }
}
