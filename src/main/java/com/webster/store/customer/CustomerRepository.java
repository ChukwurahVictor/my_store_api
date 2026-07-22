package com.webster.store.customer;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    Optional<Customer> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<Customer> findByIdAndDeletedAtIsNull(UUID id);
    List<Customer> findByDeletedAtIsNull();

    @Query("SELECT c FROM Customer c WHERE c.deletedAt IS NULL AND (c.createdAt > :cursor OR (c.createdAt = :cursor AND c.id > :cursorId)) ORDER BY c.createdAt ASC, c.id ASC")
    List<Customer> findByDeletedAtIsNullAfterCursor(@Param("cursor") Instant cursor, @Param("cursorId") UUID cursorId, Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.deletedAt IS NULL ORDER BY c.createdAt ASC, c.id ASC")
    List<Customer> findByDeletedAtIsNullPaged(Pageable pageable);
}
