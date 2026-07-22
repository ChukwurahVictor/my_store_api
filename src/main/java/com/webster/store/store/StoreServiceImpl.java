package com.webster.store.store;

import com.webster.store.auth.security.StoreAccessGuard;
import com.webster.store.common.dto.CursorPage;
import com.webster.store.common.dto.CursorUtils;
import com.webster.store.common.exception.BadRequestException;
import com.webster.store.common.exception.DuplicateResourceException;
import com.webster.store.common.exception.ResourceNotFoundException;
import com.webster.store.contact.Contact;
import com.webster.store.contact.ContactRepository;
import com.webster.store.contact.ContactService;
import com.webster.store.contact.dto.ContactResponse;
import com.webster.store.role.StoreRoleService;
import com.webster.store.store.dto.*;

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
public class StoreServiceImpl implements StoreService {

    private final StoreRepository storeRepository;
    private final StoreContactRepository storeContactRepository;
    private final ContactRepository contactRepository;
    private final ContactService contactService;
    private final StoreRoleService storeRoleService;
    private final StoreAccessGuard storeAccessGuard;

    @Override
    @Transactional
    public StoreResponse create(CreateStoreRequest request) {
        storeRepository.findByRcId(request.getRcId()).ifPresent(s -> {
            throw new DuplicateResourceException("Store with rcId '" + request.getRcId() + "' already exists");
        });

        Contact ownerContact;
        if (request.getNewOwner() != null) {
            ContactResponse newOwnerResponse = contactService.create(request.getNewOwner());
            ownerContact = contactRepository.findById(newOwnerResponse.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Failed to locate created owner contact"));
        } else if (request.getOwnerContactId() != null) {
            ownerContact = contactRepository.findById(request.getOwnerContactId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner contact not found with id: " + request.getOwnerContactId()));
        } else {
            UUID authenticatedContactId = storeAccessGuard.getAuthenticatedContactId();
            ownerContact = contactRepository.findById(authenticatedContactId)
                    .orElseThrow(() -> new ResourceNotFoundException("Authenticated contact not found"));
        }

        Store store = new Store();
        store.setName(request.getName());
        store.setAddress(request.getAddress());
        store.setRcId(request.getRcId());

        if (request.getCurrencyCode() != null) {
            store.setCurrencyCode(request.getCurrencyCode());
        }

        if (request.getParentStoreId() != null) {
            Store parent = storeRepository.findById(request.getParentStoreId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent store not found"));
            store.setParent(parent);
        }

        Store savedStore = storeRepository.save(store);

        StoreContact storeContact = new StoreContact();
        storeContact.setStore(savedStore);
        storeContact.setContact(ownerContact);
        storeContact.setRole("OWNER");
        storeContactRepository.save(storeContact);

        return StoreResponse.from(savedStore);
    }

    @Override
    public StoreResponse getById(UUID id) {
        return StoreResponse.from(findStoreOrThrow(id));
    }

    @Override
    public CursorPage<StoreResponse> getAll(String cursor, int size) {
        List<Store> stores;
        if (cursor != null) {
            CursorUtils.DecodedCursor decoded = CursorUtils.decode(cursor);
            stores = storeRepository.findByDeletedAtIsNullAfterCursor(decoded.createdAt(), decoded.id(), PageRequest.of(0, size + 1));
        } else {
            stores = storeRepository.findByDeletedAtIsNullPaged(PageRequest.of(0, size + 1));
        }
        return buildPage(stores, size);
    }

    @Override
    public CursorPage<StoreResponse> getAllForContact(UUID contactId, String cursor, int size) {
        List<Store> allStores = storeContactRepository.findByContactId(contactId).stream()
                .map(StoreContact::getStore)
                .filter(s -> s.getDeletedAt() == null)
                .sorted((a, b) -> {
                    int cmp = a.getCreatedAt().compareTo(b.getCreatedAt());
                    return cmp != 0 ? cmp : a.getId().compareTo(b.getId());
                })
                .toList();

        List<Store> filtered;
        if (cursor != null) {
            CursorUtils.DecodedCursor decoded = CursorUtils.decode(cursor);
            filtered = allStores.stream()
                    .filter(s -> s.getCreatedAt().isAfter(decoded.createdAt()) ||
                            (s.getCreatedAt().equals(decoded.createdAt()) && s.getId().compareTo(decoded.id()) > 0))
                    .limit(size + 1)
                    .toList();
        } else {
            filtered = allStores.stream().limit(size + 1).toList();
        }
        return buildPage(filtered, size);
    }

    @Override
    @Transactional
    public StoreResponse update(UUID id, UpdateStoreRequest request) {
        Store store = findStoreOrThrow(id);

        if (request.getName() != null) store.setName(request.getName());
        if (request.getAddress() != null) store.setAddress(request.getAddress());
        if (request.getCurrencyCode() != null) store.setCurrencyCode(request.getCurrencyCode());

        if (request.getParentStoreId() != null) {
            Store parent = storeRepository.findById(request.getParentStoreId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent store not found"));
            store.setParent(parent);
        }

        return StoreResponse.from(storeRepository.save(store));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Store store = findStoreOrThrow(id);
        store.setDeletedAt(Instant.now());
        storeRepository.save(store);
    }

    @Override
    public List<StoreResponse> getSubsidiaries(UUID parentId) {
        return storeRepository.findByParentIdAndDeletedAtIsNull(parentId).stream()
                .map(StoreResponse::from).toList();
    }

    @Override
    @Transactional
    public StoreContactResponse addContactToStore(UUID storeId, CreateStoreContactRequest request) {
        Store store = findStoreOrThrow(storeId);
        Contact contact = contactRepository.findById(request.getContactId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + request.getContactId()));

        if (storeContactRepository.existsByStoreIdAndContactId(storeId, request.getContactId())) {
            throw new DuplicateResourceException("Contact is already attached to this store");
        }

        String role = request.getRole().trim().toUpperCase();
        if (!storeRoleService.isValidRoleForStore(role, storeId)) {
            throw new BadRequestException("Role '" + request.getRole() + "' is not valid for this store");
        }

        StoreContact storeContact = new StoreContact();
        storeContact.setStore(store);
        storeContact.setContact(contact);
        storeContact.setRole(role);

        return StoreContactResponse.from(storeContactRepository.save(storeContact));
    }

    @Override
    public List<StoreContactResponse> getStoreContacts(UUID storeId) {
        findStoreOrThrow(storeId);
        return storeContactRepository.findByStoreId(storeId).stream()
                .map(StoreContactResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public void removeContactFromStore(UUID storeId, UUID contactId) {
        findStoreOrThrow(storeId);
        List<StoreContact> contacts = storeContactRepository.findByStoreIdAndContactId(storeId, contactId);
        if (contacts.isEmpty()) {
            throw new ResourceNotFoundException("Contact is not bound to this store");
        }
        StoreContact sc = contacts.get(0);
        if ("OWNER".equalsIgnoreCase(sc.getRole())) {
            long ownerCount = storeContactRepository.findByStoreId(storeId).stream()
                    .filter(c -> "OWNER".equalsIgnoreCase(c.getRole()))
                    .count();
            if (ownerCount <= 1) {
                throw new BadRequestException("Cannot remove the sole OWNER of the store");
            }
        }
        storeContactRepository.delete(sc);
    }

    private Store findStoreOrThrow(UUID id) {
        return storeRepository.findById(id)
                .filter(s -> s.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + id));
    }

    private CursorPage<StoreResponse> buildPage(List<Store> stores, int size) {
        boolean hasNext = stores.size() > size;
        List<Store> pageItems = hasNext ? stores.subList(0, size) : stores;
        List<StoreResponse> responses = pageItems.stream().map(StoreResponse::from).toList();
        String nextCursor = hasNext ? CursorUtils.encode(pageItems.get(pageItems.size() - 1).getCreatedAt(), pageItems.get(pageItems.size() - 1).getId()) : null;
        return new CursorPage<>(responses, nextCursor, hasNext, responses.size());
    }
}
