package com.webster.store.item;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.common.dto.CursorUtils;
import com.webster.store.item.dto.CreateItemRequest;
import com.webster.store.item.dto.UpdateItemRequest;
import com.webster.store.item.dto.ItemResponse;
import com.webster.store.contact.Contact;
import com.webster.store.store.Store;
import com.webster.store.common.exception.DuplicateResourceException;
import com.webster.store.common.exception.ResourceNotFoundException;
import com.webster.store.contact.ContactRepository;
import com.webster.store.store.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemVersionRepository itemVersionRepository;
    private final StoreRepository storeRepository;
    private final ContactRepository contactRepository;

    @Override
    @Transactional
    public ItemResponse create(UUID storeId, CreateItemRequest request, UUID changedById) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found"));

        if (itemRepository.existsByStoreIdAndSku(storeId, request.getSku())) {
            throw new DuplicateResourceException("Item with SKU '" + request.getSku() + "' already exists in this store");
        }

        Contact changedBy = contactRepository.findById(changedById)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));

        Item item = new Item();
        item.setStore(store);
        item.setName(request.getName());
        item.setSku(request.getSku());
        item.setType(request.getType());
        item.setUnitPrice(request.getUnitPrice());
        item.setUnit(request.getUnit());
        item = itemRepository.save(item);

        createVersion(item, changedBy);

        return ItemResponse.from(item);
    }

    @Override
    public ItemResponse getById(UUID id) {
        return ItemResponse.from(findItemOrThrow(id));
    }

    @Override
    public CursorPage<ItemResponse> getByStoreId(UUID storeId, String cursor, int size) {
        List<Item> items;
        if (cursor != null) {
            CursorUtils.DecodedCursor decoded = CursorUtils.decode(cursor);
            items = itemRepository.findByStoreIdAfterCursor(storeId, decoded.createdAt(), decoded.id(), PageRequest.of(0, size + 1));
        } else {
            items = itemRepository.findByStoreIdPaged(storeId, PageRequest.of(0, size + 1));
        }
        boolean hasNext = items.size() > size;
        List<Item> pageItems = hasNext ? items.subList(0, size) : items;
        List<ItemResponse> responses = pageItems.stream().map(ItemResponse::from).toList();
        String nextCursor = hasNext ? CursorUtils.encode(pageItems.get(pageItems.size() - 1).getCreatedAt(), pageItems.get(pageItems.size() - 1).getId()) : null;
        return new CursorPage<>(responses, nextCursor, hasNext, responses.size());
    }

    @Override
    @Transactional
    public ItemResponse update(UUID id, UpdateItemRequest request, UUID changedById) {
        Item item = findItemOrThrow(id);
        Contact changedBy = contactRepository.findById(changedById)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));

        if (request.getName() != null) item.setName(request.getName());
        if (request.getUnitPrice() != null) item.setUnitPrice(request.getUnitPrice());
        if (request.getUnit() != null) item.setUnit(request.getUnit());

        item = itemRepository.save(item);
        createVersion(item, changedBy);

        return ItemResponse.from(item);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Item item = findItemOrThrow(id);
        item.setDeletedAt(Instant.now());
        itemRepository.save(item);
    }

    private void createVersion(Item item, Contact changedBy) {
        ItemVersion version = new ItemVersion();
        version.setItem(item);
        version.setName(item.getName());
        version.setUnitPrice(item.getUnitPrice());
        version.setUnit(item.getUnit());
        version.setChangedBy(changedBy);
        itemVersionRepository.save(version);
    }

    private Item findItemOrThrow(UUID id) {
        return itemRepository.findById(id)
                .filter(i -> i.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));
    }
}
