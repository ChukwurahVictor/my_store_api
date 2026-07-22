package com.webster.store.contact;

import com.webster.store.common.dto.CursorPage;
import com.webster.store.common.dto.CursorUtils;
import com.webster.store.contact.dto.CreateContactRequest;
import com.webster.store.contact.dto.ContactResponse;
import com.webster.store.common.exception.DuplicateResourceException;
import com.webster.store.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public ContactResponse create(CreateContactRequest request) {
        if (contactRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Contact with email '" + request.getEmail() + "' already exists");
        }

        Contact contact = new Contact();
        contact.setFirstname(request.getFirstname());
        contact.setMiddleName(request.getMiddleName());
        contact.setLastname(request.getLastname());
        contact.setEmail(request.getEmail());
        contact.setPassword(passwordEncoder.encode(request.getPassword()));
        contact.setDob(request.getDob());
        contact.setGender(request.getGender());

        return ContactResponse.from(contactRepository.save(contact));
    }

    @Override
    public ContactResponse getById(UUID id) {
        return ContactResponse.from(contactRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + id)));
    }

    @Override
    public CursorPage<ContactResponse> getAll(String cursor, int size) {
        List<Contact> contacts;
        if (cursor != null) {
            CursorUtils.DecodedCursor decoded = CursorUtils.decode(cursor);
            contacts = contactRepository.findByDeletedAtIsNullAfterCursor(decoded.createdAt(), decoded.id(), PageRequest.of(0, size + 1));
        } else {
            contacts = contactRepository.findByDeletedAtIsNullPaged(PageRequest.of(0, size + 1));
        }
        boolean hasNext = contacts.size() > size;
        List<Contact> pageItems = hasNext ? contacts.subList(0, size) : contacts;
        List<ContactResponse> responses = pageItems.stream().map(ContactResponse::from).toList();
        String nextCursor = hasNext ? CursorUtils.encode(pageItems.get(pageItems.size() - 1).getCreatedAt(), pageItems.get(pageItems.size() - 1).getId()) : null;
        return new CursorPage<>(responses, nextCursor, hasNext, responses.size());
    }
}
