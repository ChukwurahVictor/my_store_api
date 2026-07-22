package com.webster.store.contact;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContactRepository extends JpaRepository<Contact, UUID> {
    Optional<Contact> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<Contact> findByIdAndDeletedAtIsNull(UUID id);
    List<Contact> findByDeletedAtIsNull();

    @Query("SELECT c FROM Contact c WHERE c.deletedAt IS NULL AND (c.createdAt > :cursor OR (c.createdAt = :cursor AND c.id > :cursorId)) ORDER BY c.createdAt ASC, c.id ASC")
    List<Contact> findByDeletedAtIsNullAfterCursor(@Param("cursor") Instant cursor, @Param("cursorId") UUID cursorId, Pageable pageable);

    @Query("SELECT c FROM Contact c WHERE c.deletedAt IS NULL ORDER BY c.createdAt ASC, c.id ASC")
    List<Contact> findByDeletedAtIsNullPaged(Pageable pageable);
}
