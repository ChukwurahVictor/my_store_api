package com.webster.store.store;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StoreContactRepository extends JpaRepository<StoreContact, UUID> {
    List<StoreContact> findByStoreId(UUID storeId);
    List<StoreContact> findByContactId(UUID contactId);
    boolean existsByStoreIdAndContactId(UUID storeId, UUID contactId);
    List<StoreContact> findByStoreIdAndContactId(UUID storeId, UUID contactId);
}
