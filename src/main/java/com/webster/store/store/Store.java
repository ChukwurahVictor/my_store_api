package com.webster.store.store;

import com.webster.store.audit.AuditLog;
import com.webster.store.common.entity.BaseEntity;
import com.webster.store.invoice.Invoice;
import com.webster.store.item.Item;
import com.webster.store.order.Order;
import com.webster.store.stock.StockReceipt;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stores")
@Getter
@Setter
@NoArgsConstructor
public class Store extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(name = "rc_id", nullable = false, unique = true)
    private String rcId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreStatus status = StoreStatus.ACTIVE;

    @Column(name = "currency_code", nullable = false)
    private String currencyCode = "NGN";

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_store_id")
    private Store parent;

    @OneToMany(mappedBy = "parent")
    private List<Store> subsidiaries = new ArrayList<>();

    @OneToMany(mappedBy = "store")
    private List<StoreContact> storeContacts = new ArrayList<>();

    @OneToMany(mappedBy = "store")
    private List<Item> items = new ArrayList<>();

    @OneToMany(mappedBy = "store")
    private List<StockReceipt> stockReceipts = new ArrayList<>();

    @OneToMany(mappedBy = "store")
    private List<Order> orders = new ArrayList<>();

    @OneToMany(mappedBy = "store")
    private List<Invoice> invoices = new ArrayList<>();

    @OneToMany(mappedBy = "store")
    private List<AuditLog> auditLogs = new ArrayList<>();
}
