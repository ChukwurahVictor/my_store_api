package com.webster.store.role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StoreRoleRepository extends JpaRepository<StoreRole, UUID> {

    List<StoreRole> findByIsSystemDefaultTrue();

    @Query("SELECT r FROM StoreRole r WHERE r.isSystemDefault = true OR (r.store IS NOT NULL AND r.store.id = :storeId)")
    List<StoreRole> findAllAvailableForStore(@Param("storeId") UUID storeId);

    Optional<StoreRole> findByNameIgnoreCaseAndIsSystemDefaultTrue(String name);

    @Query("SELECT r FROM StoreRole r WHERE UPPER(r.name) = UPPER(:name) AND (r.isSystemDefault = true OR (r.store IS NOT NULL AND r.store.id = :storeId))")
    Optional<StoreRole> findByNameAvailableForStore(@Param("name") String name, @Param("storeId") UUID storeId);

    boolean existsByNameIgnoreCaseAndStoreId(String name, UUID storeId);

    boolean existsByNameIgnoreCaseAndIsSystemDefaultTrue(String name);
}
