package com.webster.store.order;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.common.dto.CursorUtils;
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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final StoreRepository storeRepository;
    private final CustomerRepository customerRepository;
    private final ItemRepository itemRepository;
    private final ItemVersionRepository itemVersionRepository;

    @Override
    @Transactional
    public OrderResponse create(UUID storeId, CreateOrderRequest request) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found"));
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Order order = new Order();
        order.setStore(store);
        order.setCustomer(customer);
        order.setNotes(request.getNotes());
        order.setDiscount(request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO);
        order.setTax(request.getTax() != null ? request.getTax() : BigDecimal.ZERO);

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CreateOrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Item item = itemRepository.findById(itemReq.getItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

            // Get the latest version
            List<ItemVersion> versions = itemVersionRepository.findByItemIdOrderByCreatedAtDesc(item.getId());
            ItemVersion latestVersion = versions.isEmpty() ? null : versions.get(0);
            if (latestVersion == null) {
                throw new ResourceNotFoundException("No version found for item: " + item.getId());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setItem(item);
            orderItem.setItemVersion(latestVersion);
            orderItem.setItemName(item.getName());
            orderItem.setItemPrice(item.getUnitPrice());
            orderItem.setQuantity(itemReq.getQuantity());

            subtotal = subtotal.add(item.getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
            orderItems.add(orderItem);
        }

        order.setSubtotal(subtotal);
        order.setTotalAmount(subtotal.add(order.getTax()).subtract(order.getDiscount()));
        order.setOrderItems(orderItems);

        return OrderResponse.from(orderRepository.save(order));
    }

    @Override
    public OrderResponse getById(UUID id) {
        return OrderResponse.from(orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id)));
    }

    @Override
    public CursorPage<OrderResponse> getByStoreId(UUID storeId, String cursor, int size) {
        List<Order> orders;
        if (cursor != null) {
            CursorUtils.DecodedCursor decoded = CursorUtils.decode(cursor);
            orders = orderRepository.findByStoreIdAfterCursor(storeId, decoded.createdAt(), decoded.id(), PageRequest.of(0, size + 1));
        } else {
            orders = orderRepository.findByStoreIdPaged(storeId, PageRequest.of(0, size + 1));
        }
        boolean hasNext = orders.size() > size;
        List<Order> pageItems = hasNext ? orders.subList(0, size) : orders;
        List<OrderResponse> responses = pageItems.stream().map(OrderResponse::from).toList();
        String nextCursor = hasNext ? CursorUtils.encode(pageItems.get(pageItems.size() - 1).getCreatedAt(), pageItems.get(pageItems.size() - 1).getId()) : null;
        return new CursorPage<>(responses, nextCursor, hasNext, responses.size());
    }

    @Override
    @Transactional
    public OrderResponse updateStatus(UUID id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        order.setStatus(status);
        return OrderResponse.from(orderRepository.save(order));
    }
}
