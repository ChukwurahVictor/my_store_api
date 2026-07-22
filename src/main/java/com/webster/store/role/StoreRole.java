package com.webster.store.role;

import com.webster.store.common.entity.BaseEntity;
import com.webster.store.store.Store;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "store_roles")
@Getter
@Setter
@NoArgsConstructor
public class StoreRole extends BaseEntity {

    @Column(nullable = false)
    private String name;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private Store store;

    @Column(name = "is_system_default", nullable = false)
    private boolean isSystemDefault = false;
}
