package com.webster.store.stock;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StockReceiptRepository extends JpaRepository<StockReceipt, UUID> {
    List<StockReceipt> findByStoreId(UUID storeId);
}
