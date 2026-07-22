package com.webster.store.order;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByStoreId(UUID storeId);
    List<Order> findByCustomerId(UUID customerId);
    List<Order> findByStoreIdAndStatus(UUID storeId, OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.store.id = :storeId AND (o.createdAt > :cursor OR (o.createdAt = :cursor AND o.id > :cursorId)) ORDER BY o.createdAt ASC, o.id ASC")
    List<Order> findByStoreIdAfterCursor(@Param("storeId") UUID storeId, @Param("cursor") Instant cursor, @Param("cursorId") UUID cursorId, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.store.id = :storeId ORDER BY o.createdAt ASC, o.id ASC")
    List<Order> findByStoreIdPaged(@Param("storeId") UUID storeId, Pageable pageable);
}
