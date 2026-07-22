package com.webster.store.store;

import com.webster.store.common.entity.BaseEntity;
import com.webster.store.contact.Contact;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "store_contacts", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"store_id", "contact_id"})
})
@Getter
@Setter
@NoArgsConstructor
public class StoreContact extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_id", nullable = false)
    private Contact contact;

    @Column(nullable = false)
    private String role;
}
