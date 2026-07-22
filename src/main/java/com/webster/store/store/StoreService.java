package com.webster.store.store;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.store.dto.*;

import java.util.List;
import java.util.UUID;

public interface StoreService {
    StoreResponse create(CreateStoreRequest request);
    StoreResponse getById(UUID id);
    CursorPage<StoreResponse> getAll(String cursor, int size);
    CursorPage<StoreResponse> getAllForContact(UUID contactId, String cursor, int size);
    StoreResponse update(UUID id, UpdateStoreRequest request);
    void delete(UUID id);
    List<StoreResponse> getSubsidiaries(UUID parentId);

    StoreContactResponse addContactToStore(UUID storeId, CreateStoreContactRequest request);
    List<StoreContactResponse> getStoreContacts(UUID storeId);
    void removeContactFromStore(UUID storeId, UUID contactId);
}
