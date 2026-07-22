package com.webster.store.role;

import com.webster.store.auth.security.StoreAccessGuard;
import com.webster.store.role.dto.CreateStoreRoleRequest;
import com.webster.store.role.dto.StoreRoleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stores/{storeId}/roles")
@RequiredArgsConstructor
public class StoreRoleController {

    private final StoreRoleService storeRoleService;
    private final StoreAccessGuard storeAccessGuard;

    @GetMapping
    public ResponseEntity<List<StoreRoleResponse>> getAvailableRoles(@PathVariable UUID storeId) {
        storeAccessGuard.requireStoreAccess(storeId);
        return ResponseEntity.ok(storeRoleService.getAvailableRolesForStore(storeId));
    }

    @PostMapping
    public ResponseEntity<StoreRoleResponse> createCustomRole(
            @PathVariable UUID storeId,
            @Valid @RequestBody CreateStoreRoleRequest request) {
        storeAccessGuard.requireStoreRole(storeId, "OWNER", "ADMIN");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(storeRoleService.createCustomRole(storeId, request));
    }
}
