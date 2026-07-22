package com.webster.store.role;

import com.webster.store.common.exception.DuplicateResourceException;
import com.webster.store.common.exception.ResourceNotFoundException;
import com.webster.store.role.dto.CreateStoreRoleRequest;
import com.webster.store.role.dto.StoreRoleResponse;
import com.webster.store.store.Store;
import com.webster.store.store.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreRoleServiceImpl implements StoreRoleService {

    private final StoreRoleRepository storeRoleRepository;
    private final StoreRepository storeRepository;

    private static final List<String[]> DEFAULT_ROLES = List.of(
            new String[]{"OWNER", "Store Owner with full administrative permissions"},
            new String[]{"ADMIN", "Store Administrator with full operational management rights"},
            new String[]{"MANAGER", "Store Manager handling inventory, receipts, and sales"},
            new String[]{"CASHIER", "Cashier managing checkout, sales, and invoices"},
            new String[]{"STAFF", "General staff member with basic read access"}
    );

    @Override
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void initSystemDefaultRoles() {
        for (String[] roleData : DEFAULT_ROLES) {
            String roleName = roleData[0];
            String description = roleData[1];
            if (!storeRoleRepository.existsByNameIgnoreCaseAndIsSystemDefaultTrue(roleName)) {
                StoreRole role = new StoreRole();
                role.setName(roleName);
                role.setDescription(description);
                role.setSystemDefault(true);
                role.setStore(null);
                storeRoleRepository.save(role);
            }
        }
    }

    @Override
    public List<StoreRoleResponse> getAvailableRolesForStore(UUID storeId) {
        return storeRoleRepository.findAllAvailableForStore(storeId).stream()
                .map(StoreRoleResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public StoreRoleResponse createCustomRole(UUID storeId, CreateStoreRoleRequest request) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));

        String roleName = request.getName().trim().toUpperCase();

        if (storeRoleRepository.existsByNameIgnoreCaseAndIsSystemDefaultTrue(roleName)) {
            throw new DuplicateResourceException("Role '" + roleName + "' is a system default role name");
        }

        if (storeRoleRepository.existsByNameIgnoreCaseAndStoreId(roleName, storeId)) {
            throw new DuplicateResourceException("Custom role '" + roleName + "' already exists for this store");
        }

        StoreRole role = new StoreRole();
        role.setName(roleName);
        role.setDescription(request.getDescription());
        role.setStore(store);
        role.setSystemDefault(false);

        return StoreRoleResponse.from(storeRoleRepository.save(role));
    }

    @Override
    public boolean isValidRoleForStore(String roleName, UUID storeId) {
        if (roleName == null || roleName.isBlank()) return false;
        return storeRoleRepository.findByNameAvailableForStore(roleName.trim(), storeId).isPresent();
    }
}
