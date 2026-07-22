package com.webster.store.contact;

import com.webster.store.common.entity.BaseEntity;
import com.webster.store.item.ItemVersion;
import com.webster.store.stock.StockReceipt;
import com.webster.store.store.StoreContact;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contacts")
@Getter
@Setter
@NoArgsConstructor
public class Contact extends BaseEntity {

    @Column(nullable = false)
    private String firstname;

    @Column(name = "middle_name")
    private String middleName;

    @Column(nullable = false)
    private String lastname;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    private LocalDate dob;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @OneToMany(mappedBy = "contact")
    private List<StoreContact> storeContacts = new ArrayList<>();

    @OneToMany(mappedBy = "receivedBy")
    private List<StockReceipt> stockReceipts = new ArrayList<>();

    @OneToMany(mappedBy = "changedBy")
    private List<ItemVersion> itemVersions = new ArrayList<>();
}
