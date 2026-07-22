package com.webster.store.payment;

import com.webster.store.auth.security.StoreAccessGuard;
import com.webster.store.payment.dto.CreatePaymentRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stores/{storeId}/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final StoreAccessGuard storeAccessGuard;

    @PostMapping
    public ResponseEntity<Payment> create(
            @PathVariable UUID storeId,
            @Valid @RequestBody CreatePaymentRequest request) {
        storeAccessGuard.requireStoreRole(storeId, "OWNER", "ADMIN", "MANAGER");
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.create(request));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Payment>> getByOrder(
            @PathVariable UUID storeId,
            @PathVariable UUID orderId) {
        storeAccessGuard.requireStoreAccess(storeId);
        return ResponseEntity.ok(paymentService.getByOrderId(orderId));
    }
}
