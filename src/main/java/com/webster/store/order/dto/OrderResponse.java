package com.webster.store.order.dto;

import com.webster.store.order.Order;
import com.webster.store.order.OrderItem;
import com.webster.store.order.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
public class OrderResponse {
    private UUID id;
    private UUID storeId;
    private UUID customerId;
    private OrderStatus status;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal tax;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private String notes;
    private List<OrderItemResponse> items;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    public static class OrderItemResponse {
        private UUID id;
        private UUID itemId;
        private String itemName;
        private BigDecimal itemPrice;
        private int quantity;

        public static OrderItemResponse from(OrderItem oi) {
            OrderItemResponse r = new OrderItemResponse();
            r.setId(oi.getId());
            r.setItemId(oi.getItem().getId());
            r.setItemName(oi.getItemName());
            r.setItemPrice(oi.getItemPrice());
            r.setQuantity(oi.getQuantity());
            return r;
        }
    }

    public static OrderResponse from(Order o) {
        OrderResponse r = new OrderResponse();
        r.setId(o.getId());
        r.setStoreId(o.getStore().getId());
        r.setCustomerId(o.getCustomer().getId());
        r.setStatus(o.getStatus());
        r.setSubtotal(o.getSubtotal());
        r.setDiscount(o.getDiscount());
        r.setTax(o.getTax());
        r.setTotalAmount(o.getTotalAmount());
        r.setAmountPaid(o.getAmountPaid());
        r.setNotes(o.getNotes());
        r.setItems(o.getOrderItems().stream().map(OrderItemResponse::from).toList());
        r.setCreatedAt(o.getCreatedAt());
        r.setUpdatedAt(o.getUpdatedAt());
        return r;
    }
}
