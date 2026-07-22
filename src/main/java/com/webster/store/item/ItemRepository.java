package com.webster.store.item;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ItemRepository extends JpaRepository<Item, UUID> {
    List<Item> findByStoreIdAndDeletedAtIsNull(UUID storeId);
    List<Item> findByStoreIdAndStatusAndDeletedAtIsNull(UUID storeId, ItemStatus status);
    Optional<Item> findByStoreIdAndSku(UUID storeId, String sku);
    boolean existsByStoreIdAndSku(UUID storeId, String sku);

    @Query("SELECT i FROM Item i WHERE i.store.id = :storeId AND i.deletedAt IS NULL AND (i.createdAt > :cursor OR (i.createdAt = :cursor AND i.id > :cursorId)) ORDER BY i.createdAt ASC, i.id ASC")
    List<Item> findByStoreIdAfterCursor(@Param("storeId") UUID storeId, @Param("cursor") Instant cursor, @Param("cursorId") UUID cursorId, Pageable pageable);

    @Query("SELECT i FROM Item i WHERE i.store.id = :storeId AND i.deletedAt IS NULL ORDER BY i.createdAt ASC, i.id ASC")
    List<Item> findByStoreIdPaged(@Param("storeId") UUID storeId, Pageable pageable);
}
