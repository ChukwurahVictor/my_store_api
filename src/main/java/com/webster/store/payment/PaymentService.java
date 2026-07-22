package com.webster.store.payment;

import com.webster.store.payment.dto.CreatePaymentRequest;

import java.util.List;
import java.util.UUID;

public interface PaymentService {
    Payment create(CreatePaymentRequest request);
    List<Payment> getByOrderId(UUID orderId);
}
