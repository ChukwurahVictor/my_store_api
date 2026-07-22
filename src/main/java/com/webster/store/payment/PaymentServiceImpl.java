package com.webster.store.payment;

import com.webster.store.payment.dto.CreatePaymentRequest;
import com.webster.store.order.Order;
import com.webster.store.common.exception.ResourceNotFoundException;
import com.webster.store.order.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public Payment create(CreatePaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setMethod(request.getMethod());
        payment.setAmount(request.getAmount());
        payment.setProviderRef(request.getProviderRef());
        payment.setStatus(PaymentStatus.PENDING);

        return paymentRepository.save(payment);
    }

    @Override
    public List<Payment> getByOrderId(UUID orderId) {
        return paymentRepository.findByOrderId(orderId);
    }
}
