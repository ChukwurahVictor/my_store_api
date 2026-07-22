package com.webster.store.role;

import com.webster.store.common.exception.DuplicateResourceException;
import com.webster.store.common.exception.ResourceNotFoundException;
import com.webster.store.role.dto.CreateStoreRoleRequest;
import com.webster.store.role.dto.StoreRoleResponse;
import com.webster.store.store.Store;
import com.webster.store.store.StoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreRoleServiceImplTest {

    @Mock
    private StoreRoleRepository storeRoleRepository;

    @Mock
    private StoreRepository storeRepository;

    @InjectMocks
    private StoreRoleServiceImpl storeRoleService;

    private Store store;
    private UUID storeId;
    private StoreRole systemRole;
    private StoreRole customRole;

    @BeforeEach
    void setUp() {
        storeId = UUID.randomUUID();
        store = new Store();
        store.setId(storeId);

        systemRole = new StoreRole();
        systemRole.setId(UUID.randomUUID());
        systemRole.setName("OWNER");
        systemRole.setDescription("Store Owner with full administrative permissions");
        systemRole.setSystemDefault(true);

        customRole = new StoreRole();
        customRole.setId(UUID.randomUUID());
        customRole.setName("SUPERVISOR");
        customRole.setDescription("Custom Supervisor role");
        customRole.setStore(store);
        customRole.setSystemDefault(false);
    }

    @Test
    void initSystemDefaultRoles_CreatesMissingRoles() {
        when(storeRoleRepository.existsByNameIgnoreCaseAndIsSystemDefaultTrue(anyString())).thenReturn(false);

        storeRoleService.initSystemDefaultRoles();

        verify(storeRoleRepository, times(5)).save(any(StoreRole.class));
    }

    @Test
    void initSystemDefaultRoles_SkipsExistingRoles() {
        when(storeRoleRepository.existsByNameIgnoreCaseAndIsSystemDefaultTrue(anyString())).thenReturn(true);

        storeRoleService.initSystemDefaultRoles();

        verify(storeRoleRepository, never()).save(any(StoreRole.class));
    }

    @Test
    void getAvailableRolesForStore_Success() {
        when(storeRoleRepository.findAllAvailableForStore(storeId))
                .thenReturn(List.of(systemRole, customRole));

        List<StoreRoleResponse> result = storeRoleService.getAvailableRolesForStore(storeId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("OWNER", result.get(0).getName());
        assertEquals("SUPERVISOR", result.get(1).getName());
    }

    @Test
    void createCustomRole_Success() {
        CreateStoreRoleRequest request = new CreateStoreRoleRequest();
        request.setName("Supervisor");
        request.setDescription("Custom Supervisor role");

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(storeRoleRepository.existsByNameIgnoreCaseAndIsSystemDefaultTrue("SUPERVISOR")).thenReturn(false);
        when(storeRoleRepository.existsByNameIgnoreCaseAndStoreId("SUPERVISOR", storeId)).thenReturn(false);
        when(storeRoleRepository.save(any(StoreRole.class))).thenReturn(customRole);

        StoreRoleResponse response = storeRoleService.createCustomRole(storeId, request);

        assertNotNull(response);
        assertEquals("SUPERVISOR", response.getName());
        assertFalse(response.isSystemDefault());
        assertEquals(storeId, response.getStoreId());
    }

    @Test
    void createCustomRole_StoreNotFound_ThrowsException() {
        CreateStoreRoleRequest request = new CreateStoreRoleRequest();
        request.setName("SUPERVISOR");

        when(storeRepository.findById(storeId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> storeRoleService.createCustomRole(storeId, request));
    }

    @Test
    void createCustomRole_CollisionWithSystemDefault_ThrowsException() {
        CreateStoreRoleRequest request = new CreateStoreRoleRequest();
        request.setName("OWNER");

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(storeRoleRepository.existsByNameIgnoreCaseAndIsSystemDefaultTrue("OWNER")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> storeRoleService.createCustomRole(storeId, request));
    }

    @Test
    void createCustomRole_CollisionWithCustomRole_ThrowsException() {
        CreateStoreRoleRequest request = new CreateStoreRoleRequest();
        request.setName("SUPERVISOR");

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(storeRoleRepository.existsByNameIgnoreCaseAndIsSystemDefaultTrue("SUPERVISOR")).thenReturn(false);
        when(storeRoleRepository.existsByNameIgnoreCaseAndStoreId("SUPERVISOR", storeId)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> storeRoleService.createCustomRole(storeId, request));
    }

    @Test
    void isValidRoleForStore_ReturnsTrue_WhenValid() {
        when(storeRoleRepository.findByNameAvailableForStore("SUPERVISOR", storeId))
                .thenReturn(Optional.of(customRole));

        boolean isValid = storeRoleService.isValidRoleForStore("SUPERVISOR", storeId);

        assertTrue(isValid);
    }

    @Test
    void isValidRoleForStore_ReturnsFalse_WhenInvalid() {
        when(storeRoleRepository.findByNameAvailableForStore("INVALID", storeId))
                .thenReturn(Optional.empty());

        boolean isValid = storeRoleService.isValidRoleForStore("INVALID", storeId);

        assertFalse(isValid);
    }

    @Test
    void isValidRoleForStore_ReturnsFalse_WhenNullOrBlank() {
        assertFalse(storeRoleService.isValidRoleForStore(null, storeId));
        assertFalse(storeRoleService.isValidRoleForStore("", storeId));
    }
}
