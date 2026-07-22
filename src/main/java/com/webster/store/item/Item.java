package com.webster.store.item;

import com.webster.store.common.entity.BaseEntity;
import com.webster.store.order.OrderItem;
import com.webster.store.stock.StockReceiptItem;
import com.webster.store.store.Store;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "items", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"store_id", "sku"})
})
@Getter
@Setter
@NoArgsConstructor
public class Item extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private String type;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private String unit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemStatus status = ItemStatus.ACTIVE;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @OneToMany(mappedBy = "item")
    private List<ItemVersion> versions = new ArrayList<>();

    @OneToMany(mappedBy = "item")
    private List<StockReceiptItem> stockReceiptItems = new ArrayList<>();

    @OneToMany(mappedBy = "item")
    private List<OrderItem> orderItems = new ArrayList<>();
}
