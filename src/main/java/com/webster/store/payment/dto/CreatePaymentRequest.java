package com.webster.store.payment.dto;

import com.webster.store.payment.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreatePaymentRequest {
    @NotNull
    private UUID orderId;
    @NotNull
    private PaymentMethod method;
    @NotNull @Positive
    private BigDecimal amount;
    private String providerRef;
}
