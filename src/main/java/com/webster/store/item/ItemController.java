package com.webster.store.item;

import com.webster.store.auth.security.StoreAccessGuard;
import com.webster.store.common.dto.CursorPage;
import com.webster.store.item.dto.CreateItemRequest;
import com.webster.store.item.dto.UpdateItemRequest;
import com.webster.store.item.dto.ItemResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stores/{storeId}/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;
    private final StoreAccessGuard storeAccessGuard;

    @PostMapping
    public ResponseEntity<ItemResponse> create(
            @PathVariable UUID storeId,
            @Valid @RequestBody CreateItemRequest request) {
        storeAccessGuard.requireStoreRole(storeId, "OWNER", "ADMIN", "MANAGER");
        UUID contactId = storeAccessGuard.getAuthenticatedContactId();
        return ResponseEntity.status(HttpStatus.CREATED).body(itemService.create(storeId, request, contactId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> getById(@PathVariable UUID storeId, @PathVariable UUID id) {
        storeAccessGuard.requireStoreAccess(storeId);
        return ResponseEntity.ok(itemService.getById(id));
    }

    @GetMapping
    public ResponseEntity<CursorPage<ItemResponse>> getByStore(
            @PathVariable UUID storeId,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "20") int size) {
        storeAccessGuard.requireStoreAccess(storeId);
        return ResponseEntity.ok(itemService.getByStoreId(storeId, cursor, Math.min(size, 100)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ItemResponse> update(
            @PathVariable UUID storeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateItemRequest request) {
        storeAccessGuard.requireStoreRole(storeId, "OWNER", "ADMIN", "MANAGER");
        UUID contactId = storeAccessGuard.getAuthenticatedContactId();
        return ResponseEntity.ok(itemService.update(id, request, contactId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID storeId, @PathVariable UUID id) {
        storeAccessGuard.requireStoreRole(storeId, "OWNER", "ADMIN");
        itemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
