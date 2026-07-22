package com.webster.store.auth.security;

import com.webster.store.common.exception.AccessDeniedException;
import com.webster.store.store.StoreContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class StoreAccessGuard {

    private final StoreContactRepository storeContactRepository;

    public UUID getAuthenticatedContactId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new AccessDeniedException("Not authenticated");
        }
        return (UUID) auth.getPrincipal();
    }

    public void requireStoreAccess(UUID storeId) {
        UUID contactId = getAuthenticatedContactId();
        if (!storeContactRepository.existsByStoreIdAndContactId(storeId, contactId)) {
            throw new AccessDeniedException("You do not have access to this store");
        }
    }

    public void requireStoreRole(UUID storeId, String... allowedRoles) {
        UUID contactId = getAuthenticatedContactId();
        var storeContacts = storeContactRepository.findByStoreIdAndContactId(storeId, contactId);
        if (storeContacts.isEmpty()) {
            throw new AccessDeniedException("You do not have access to this store");
        }
        String role = storeContacts.get(0).getRole();
        for (String allowed : allowedRoles) {
            if (allowed.equalsIgnoreCase(role)) {
                return;
            }
        }
        throw new AccessDeniedException("Insufficient role for this operation");
    }
}
