package com.webster.store.role;

import com.webster.store.role.dto.CreateStoreRoleRequest;
import com.webster.store.role.dto.StoreRoleResponse;

import java.util.List;
import java.util.UUID;

public interface StoreRoleService {
    void initSystemDefaultRoles();
    List<StoreRoleResponse> getAvailableRolesForStore(UUID storeId);
    StoreRoleResponse createCustomRole(UUID storeId, CreateStoreRoleRequest request);
    boolean isValidRoleForStore(String roleName, UUID storeId);
}
