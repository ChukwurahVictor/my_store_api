package com.webster.store.store;

import com.webster.store.auth.security.StoreAccessGuard;
import com.webster.store.common.dto.CursorPage;
import com.webster.store.store.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;
    private final StoreAccessGuard storeAccessGuard;

    @PostMapping
    public ResponseEntity<StoreResponse> create(@Valid @RequestBody CreateStoreRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(storeService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StoreResponse> getById(@PathVariable UUID id) {
        storeAccessGuard.requireStoreAccess(id);
        return ResponseEntity.ok(storeService.getById(id));
    }

    @GetMapping
    public ResponseEntity<CursorPage<StoreResponse>> getAll(
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "20") int size) {
        UUID contactId = storeAccessGuard.getAuthenticatedContactId();
        return ResponseEntity.ok(storeService.getAllForContact(contactId, cursor, Math.min(size, 100)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<StoreResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateStoreRequest request) {
        storeAccessGuard.requireStoreRole(id, "OWNER", "ADMIN");
        return ResponseEntity.ok(storeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        storeAccessGuard.requireStoreRole(id, "OWNER");
        storeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/subsidiaries")
    public ResponseEntity<List<StoreResponse>> getSubsidiaries(@PathVariable UUID id) {
        storeAccessGuard.requireStoreAccess(id);
        return ResponseEntity.ok(storeService.getSubsidiaries(id));
    }

    @PostMapping("/{id}/contacts")
    public ResponseEntity<StoreContactResponse> addContactToStore(
            @PathVariable UUID id,
            @Valid @RequestBody CreateStoreContactRequest request) {
        storeAccessGuard.requireStoreRole(id, "OWNER", "ADMIN");
        return ResponseEntity.status(HttpStatus.CREATED).body(storeService.addContactToStore(id, request));
    }

    @GetMapping("/{id}/contacts")
    public ResponseEntity<List<StoreContactResponse>> getStoreContacts(@PathVariable UUID id) {
        storeAccessGuard.requireStoreAccess(id);
        return ResponseEntity.ok(storeService.getStoreContacts(id));
    }

    @DeleteMapping("/{id}/contacts/{contactId}")
    public ResponseEntity<Void> removeContactFromStore(
            @PathVariable UUID id,
            @PathVariable UUID contactId) {
        storeAccessGuard.requireStoreRole(id, "OWNER", "ADMIN");
        storeService.removeContactFromStore(id, contactId);
        return ResponseEntity.noContent().build();
    }
}
