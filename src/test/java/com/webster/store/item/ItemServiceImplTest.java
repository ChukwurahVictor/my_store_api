package com.webster.store.item;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.item.dto.CreateItemRequest;
import com.webster.store.item.dto.UpdateItemRequest;
import com.webster.store.item.dto.ItemResponse;
import com.webster.store.contact.Contact;
import com.webster.store.contact.ContactRepository;
import com.webster.store.store.Store;
import com.webster.store.store.StoreRepository;
import com.webster.store.common.exception.DuplicateResourceException;
import com.webster.store.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemVersionRepository itemVersionRepository;

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private ContactRepository contactRepository;

    @InjectMocks
    private ItemServiceImpl itemService;

    private Store store;
    private Contact contact;
    private Item item;
    private UUID storeId;
    private UUID contactId;
    private UUID itemId;
    private String sku;

    @BeforeEach
    void setUp() {
        storeId = UUID.randomUUID();
        contactId = UUID.randomUUID();
        itemId = UUID.randomUUID();
        sku = "SKU-1234";

        store = new Store();
        store.setId(storeId);

        contact = new Contact();
        contact.setId(contactId);

        item = new Item();
        item.setId(itemId);
        item.setStore(store);
        item.setName("Test Item");
        item.setSku(sku);
        item.setType("STANDARD");
        item.setUnitPrice(BigDecimal.TEN);
        item.setUnit("PCS");
        item.setStatus(ItemStatus.ACTIVE);
        item.setCreatedAt(Instant.now());
    }

    @Test
    void create_Success() {
        CreateItemRequest request = new CreateItemRequest();
        request.setName("Test Item");
        request.setSku(sku);
        request.setType("STANDARD");
        request.setUnitPrice(BigDecimal.TEN);
        request.setUnit("PCS");

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(itemRepository.existsByStoreIdAndSku(storeId, sku)).thenReturn(false);
        when(contactRepository.findById(contactId)).thenReturn(Optional.of(contact));
        when(itemRepository.save(any(Item.class))).thenReturn(item);

        ItemResponse response = itemService.create(storeId, request, contactId);

        assertNotNull(response);
        assertEquals(itemId, response.getId());
        assertEquals(sku, response.getSku());
        verify(itemVersionRepository).save(any(ItemVersion.class));
    }

    @Test
    void create_DuplicateSku_ThrowsException() {
        CreateItemRequest request = new CreateItemRequest();
        request.setSku(sku);

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(itemRepository.existsByStoreIdAndSku(storeId, sku)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> itemService.create(storeId, request, contactId));
    }

    @Test
    void getById_Success() {
        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));

        ItemResponse response = itemService.getById(itemId);

        assertNotNull(response);
        assertEquals(itemId, response.getId());
    }

    @Test
    void getById_NotFound_ThrowsException() {
        when(itemRepository.findById(itemId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> itemService.getById(itemId));
    }

    @Test
    void getById_SoftDeleted_ThrowsException() {
        item.setDeletedAt(Instant.now());
        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));

        assertThrows(ResourceNotFoundException.class, () -> itemService.getById(itemId));
    }

    @Test
    void update_Success() {
        UpdateItemRequest request = new UpdateItemRequest();
        request.setName("Updated Item Name");
        request.setUnitPrice(BigDecimal.valueOf(15.0));

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(contactRepository.findById(contactId)).thenReturn(Optional.of(contact));
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ItemResponse response = itemService.update(itemId, request, contactId);

        assertNotNull(response);
        assertEquals("Updated Item Name", response.getName());
        assertEquals(BigDecimal.valueOf(15.0), response.getUnitPrice());
        verify(itemVersionRepository).save(any(ItemVersion.class));
    }

    @Test
    void delete_Success() {
        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));

        itemService.delete(itemId);

        assertNotNull(item.getDeletedAt());
        verify(itemRepository).save(item);
    }
}
