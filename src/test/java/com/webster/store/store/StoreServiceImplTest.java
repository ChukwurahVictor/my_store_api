package com.webster.store.store;

import com.webster.store.auth.security.StoreAccessGuard;
import com.webster.store.common.dto.CursorPage;
import com.webster.store.contact.Contact;
import com.webster.store.contact.ContactRepository;
import com.webster.store.contact.ContactService;
import com.webster.store.role.StoreRoleService;
import com.webster.store.store.dto.CreateStoreRequest;
import com.webster.store.store.dto.UpdateStoreRequest;
import com.webster.store.store.dto.StoreResponse;
import com.webster.store.store.dto.CreateStoreContactRequest;
import com.webster.store.store.dto.StoreContactResponse;
import com.webster.store.common.exception.DuplicateResourceException;
import com.webster.store.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreServiceImplTest {

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private StoreContactRepository storeContactRepository;

    @Mock
    private ContactRepository contactRepository;

    @Mock
    private ContactService contactService;

    @Mock
    private StoreRoleService storeRoleService;

    @Mock
    private StoreAccessGuard storeAccessGuard;

    @InjectMocks
    private StoreServiceImpl storeService;

    private Store store;
    private Contact contact;
    private UUID storeId;
    private UUID contactId;
    private String rcId;

    @BeforeEach
    void setUp() {
        storeId = UUID.randomUUID();
        contactId = UUID.randomUUID();
        rcId = "RC-123456";

        store = new Store();
        store.setId(storeId);
        store.setName("Test Store");
        store.setAddress("123 Main St");
        store.setRcId(rcId);
        store.setCurrencyCode("USD");
        store.setCreatedAt(Instant.now());
        store.setUpdatedAt(Instant.now());

        contact = new Contact();
        contact.setId(contactId);
        contact.setFirstname("Owner");
        contact.setLastname("User");
    }

    @Test
    void create_Success_WithOwnerContactId() {
        CreateStoreRequest request = new CreateStoreRequest();
        request.setName("Test Store");
        request.setAddress("123 Main St");
        request.setRcId(rcId);
        request.setCurrencyCode("USD");
        request.setOwnerContactId(contactId);

        when(storeRepository.findByRcId(rcId)).thenReturn(Optional.empty());
        when(contactRepository.findById(contactId)).thenReturn(Optional.of(contact));
        when(storeRepository.save(any(Store.class))).thenReturn(store);

        StoreResponse response = storeService.create(request);

        assertNotNull(response);
        assertEquals(storeId, response.getId());
        verify(storeContactRepository).save(any(StoreContact.class));
    }

    @Test
    void create_Success_WithAuthenticatedUser() {
        CreateStoreRequest request = new CreateStoreRequest();
        request.setName("Test Store");
        request.setAddress("123 Main St");
        request.setRcId(rcId);
        request.setCurrencyCode("USD");

        when(storeRepository.findByRcId(rcId)).thenReturn(Optional.empty());
        when(storeAccessGuard.getAuthenticatedContactId()).thenReturn(contactId);
        when(contactRepository.findById(contactId)).thenReturn(Optional.of(contact));
        when(storeRepository.save(any(Store.class))).thenReturn(store);

        StoreResponse response = storeService.create(request);

        assertNotNull(response);
        assertEquals(storeId, response.getId());
        verify(storeContactRepository).save(any(StoreContact.class));
    }

    @Test
    void create_DuplicateRcId_ThrowsException() {
        CreateStoreRequest request = new CreateStoreRequest();
        request.setRcId(rcId);

        when(storeRepository.findByRcId(rcId)).thenReturn(Optional.of(store));

        assertThrows(DuplicateResourceException.class, () -> storeService.create(request));
        verify(storeRepository, never()).save(any(Store.class));
    }

    @Test
    void getById_Success() {
        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));

        StoreResponse response = storeService.getById(storeId);

        assertNotNull(response);
        assertEquals(storeId, response.getId());
    }

    @Test
    void getById_NotFound_ThrowsException() {
        when(storeRepository.findById(storeId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> storeService.getById(storeId));
    }

    @Test
    void getById_SoftDeleted_ThrowsException() {
        store.setDeletedAt(Instant.now());
        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));

        assertThrows(ResourceNotFoundException.class, () -> storeService.getById(storeId));
    }

    @Test
    void getAll_NoCursor() {
        when(storeRepository.findByDeletedAtIsNullPaged(any(Pageable.class)))
                .thenReturn(List.of(store));

        CursorPage<StoreResponse> page = storeService.getAll(null, 10);

        assertNotNull(page);
        assertEquals(1, page.getItems().size());
        assertFalse(page.isHasNext());
        assertNull(page.getNextCursor());
    }

    @Test
    void update_Success() {
        UpdateStoreRequest request = new UpdateStoreRequest();
        request.setName("Updated Store Name");

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(storeRepository.save(any(Store.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StoreResponse response = storeService.update(storeId, request);

        assertNotNull(response);
        assertEquals("Updated Store Name", response.getName());
    }

    @Test
    void delete_Success() {
        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));

        storeService.delete(storeId);

        assertNotNull(store.getDeletedAt());
        verify(storeRepository).save(store);
    }

    @Test
    void getSubsidiaries_Success() {
        UUID parentId = UUID.randomUUID();
        when(storeRepository.findByParentIdAndDeletedAtIsNull(parentId))
                .thenReturn(List.of(store));

        List<StoreResponse> list = storeService.getSubsidiaries(parentId);

        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals(storeId, list.get(0).getId());
    }

    @Test
    void addContactToStore_Success() {
        CreateStoreContactRequest request = new CreateStoreContactRequest();
        request.setContactId(contactId);
        request.setRole("MANAGER");

        StoreContact storeContact = new StoreContact();
        storeContact.setStore(store);
        storeContact.setContact(contact);
        storeContact.setRole("MANAGER");

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(contactRepository.findById(contactId)).thenReturn(Optional.of(contact));
        when(storeContactRepository.existsByStoreIdAndContactId(storeId, contactId)).thenReturn(false);
        when(storeRoleService.isValidRoleForStore("MANAGER", storeId)).thenReturn(true);
        when(storeContactRepository.save(any(StoreContact.class))).thenReturn(storeContact);

        StoreContactResponse response = storeService.addContactToStore(storeId, request);

        assertNotNull(response);
        assertEquals("MANAGER", response.getRole());
    }

    @Test
    void removeContactFromStore_Success() {
        StoreContact sc = new StoreContact();
        sc.setStore(store);
        sc.setContact(contact);
        sc.setRole("MANAGER");

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(storeContactRepository.findByStoreIdAndContactId(storeId, contactId))
                .thenReturn(List.of(sc));

        storeService.removeContactFromStore(storeId, contactId);

        verify(storeContactRepository).delete(sc);
    }
}
