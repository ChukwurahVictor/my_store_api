package com.webster.store.order;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.order.dto.CreateOrderRequest;
import com.webster.store.order.dto.OrderResponse;
import com.webster.store.customer.Customer;
import com.webster.store.customer.CustomerRepository;
import com.webster.store.item.Item;
import com.webster.store.item.ItemRepository;
import com.webster.store.item.ItemVersion;
import com.webster.store.item.ItemVersionRepository;
import com.webster.store.store.Store;
import com.webster.store.store.StoreRepository;
import com.webster.store.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemVersionRepository itemVersionRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Store store;
    private Customer customer;
    private Item item;
    private ItemVersion itemVersion;
    private Order order;

    private UUID storeId;
    private UUID customerId;
    private UUID itemId;
    private UUID orderId;

    @BeforeEach
    void setUp() {
        storeId = UUID.randomUUID();
        customerId = UUID.randomUUID();
        itemId = UUID.randomUUID();
        orderId = UUID.randomUUID();

        store = new Store();
        store.setId(storeId);

        customer = new Customer();
        customer.setId(customerId);

        item = new Item();
        item.setId(itemId);
        item.setName("Product Name");
        item.setUnitPrice(BigDecimal.valueOf(100.0));
        item.setStore(store);

        itemVersion = new ItemVersion();
        itemVersion.setId(UUID.randomUUID());
        itemVersion.setItem(item);
        itemVersion.setName("Product Name");
        itemVersion.setUnitPrice(BigDecimal.valueOf(100.0));

        order = new Order();
        order.setId(orderId);
        order.setStore(store);
        order.setCustomer(customer);
        order.setSubtotal(BigDecimal.valueOf(100.0));
        order.setTotalAmount(BigDecimal.valueOf(100.0));
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());
    }

    @Test
    void create_Success() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(customerId);
        request.setDiscount(BigDecimal.ZERO);
        request.setTax(BigDecimal.ZERO);

        CreateOrderRequest.OrderItemRequest itemReq = new CreateOrderRequest.OrderItemRequest();
        itemReq.setItemId(itemId);
        itemReq.setQuantity(2);
        request.setItems(List.of(itemReq));

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(itemVersionRepository.findByItemIdOrderByCreatedAtDesc(itemId))
                .thenReturn(List.of(itemVersion));

        // Mock save
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(orderId);
            return savedOrder;
        });

        OrderResponse response = orderService.create(storeId, request);

        assertNotNull(response);
        assertEquals(orderId, response.getId());
        assertEquals(BigDecimal.valueOf(200.0), response.getTotalAmount());
    }

    @Test
    void create_StoreNotFound_ThrowsException() {
        CreateOrderRequest request = new CreateOrderRequest();
        when(storeRepository.findById(storeId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.create(storeId, request));
    }

    @Test
    void create_ItemNotFound_ThrowsException() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(customerId);
        CreateOrderRequest.OrderItemRequest itemReq = new CreateOrderRequest.OrderItemRequest();
        itemReq.setItemId(itemId);
        request.setItems(List.of(itemReq));

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(itemRepository.findById(itemId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.create(storeId, request));
    }

    @Test
    void getById_Success() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.getById(orderId);

        assertNotNull(response);
        assertEquals(orderId, response.getId());
    }

    @Test
    void getById_NotFound_ThrowsException() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.getById(orderId));
    }

    @Test
    void updateStatus_Success() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.updateStatus(orderId, OrderStatus.FULFILLED);

        assertNotNull(response);
        assertEquals(OrderStatus.FULFILLED, response.getStatus());
    }
}
