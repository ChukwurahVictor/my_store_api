package com.webster.store.item;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.item.dto.CreateItemRequest;
import com.webster.store.item.dto.UpdateItemRequest;
import com.webster.store.item.dto.ItemResponse;

import java.util.UUID;

public interface ItemService {
    ItemResponse create(UUID storeId, CreateItemRequest request, UUID changedById);
    ItemResponse getById(UUID id);
    CursorPage<ItemResponse> getByStoreId(UUID storeId, String cursor, int size);
    ItemResponse update(UUID id, UpdateItemRequest request, UUID changedById);
    void delete(UUID id);
}
