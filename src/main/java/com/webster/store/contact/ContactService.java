package com.webster.store.contact;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.contact.dto.CreateContactRequest;
import com.webster.store.contact.dto.ContactResponse;

import java.util.UUID;

public interface ContactService {
    ContactResponse create(CreateContactRequest request);
    ContactResponse getById(UUID id);
    CursorPage<ContactResponse> getAll(String cursor, int size);
}
