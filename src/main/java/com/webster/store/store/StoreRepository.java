package com.webster.store.store;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StoreRepository extends JpaRepository<Store, UUID> {
    Optional<Store> findByRcId(String rcId);
    List<Store> findByStatusAndDeletedAtIsNull(StoreStatus status);
    List<Store> findByParentIdAndDeletedAtIsNull(UUID parentId);
    List<Store> findByDeletedAtIsNull();

    @Query("SELECT s FROM Store s WHERE s.deletedAt IS NULL AND (s.createdAt > :cursor OR (s.createdAt = :cursor AND s.id > :cursorId)) ORDER BY s.createdAt ASC, s.id ASC")
    List<Store> findByDeletedAtIsNullAfterCursor(@Param("cursor") Instant cursor, @Param("cursorId") UUID cursorId, Pageable pageable);

    @Query("SELECT s FROM Store s WHERE s.deletedAt IS NULL ORDER BY s.createdAt ASC, s.id ASC")
    List<Store> findByDeletedAtIsNullPaged(Pageable pageable);
}
