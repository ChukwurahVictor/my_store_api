package com.webster.store.item;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ItemVersionRepository extends JpaRepository<ItemVersion, UUID> {
    List<ItemVersion> findByItemIdOrderByCreatedAtDesc(UUID itemId);
}
