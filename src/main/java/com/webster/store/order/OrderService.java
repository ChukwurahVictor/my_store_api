package com.webster.store.order;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.order.dto.CreateOrderRequest;
import com.webster.store.order.dto.OrderResponse;

import java.util.UUID;

public interface OrderService {
    OrderResponse create(UUID storeId, CreateOrderRequest request);
    OrderResponse getById(UUID id);
    CursorPage<OrderResponse> getByStoreId(UUID storeId, String cursor, int size);
    OrderResponse updateStatus(UUID id, OrderStatus status);
}
