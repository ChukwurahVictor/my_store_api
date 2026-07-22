package com.webster.store.order;

import com.webster.store.auth.security.StoreAccessGuard;
import com.webster.store.common.dto.CursorPage;
import com.webster.store.order.dto.CreateOrderRequest;
import com.webster.store.order.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stores/{storeId}/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final StoreAccessGuard storeAccessGuard;

    @PostMapping
    public ResponseEntity<OrderResponse> create(
            @PathVariable UUID storeId,
            @Valid @RequestBody CreateOrderRequest request) {
        storeAccessGuard.requireStoreRole(storeId, "OWNER", "ADMIN", "MANAGER");
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(storeId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@PathVariable UUID storeId, @PathVariable UUID id) {
        storeAccessGuard.requireStoreAccess(storeId);
        return ResponseEntity.ok(orderService.getById(id));
    }

    @GetMapping
    public ResponseEntity<CursorPage<OrderResponse>> getByStore(
            @PathVariable UUID storeId,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "20") int size) {
        storeAccessGuard.requireStoreAccess(storeId);
        return ResponseEntity.ok(orderService.getByStoreId(storeId, cursor, Math.min(size, 100)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(
            @PathVariable UUID storeId,
            @PathVariable UUID id,
            @RequestParam OrderStatus status) {
        storeAccessGuard.requireStoreRole(storeId, "OWNER", "ADMIN", "MANAGER");
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }
}
