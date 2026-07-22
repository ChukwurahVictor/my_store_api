package com.webster.store.common.seeder;

import com.webster.store.contact.Contact;
import com.webster.store.contact.ContactRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminSeeder {

    private final ContactRepository contactRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.firstname:Super}")
    private String adminFirstname;

    @Value("${app.admin.lastname:Admin}")
    private String adminLastname;

    @Value("${app.admin.email:admin@store.com}")
    private String adminEmail;

    @Value("${app.admin.password:AdminPassword123!}")
    private String adminPassword;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedAdminUser() {
        if (contactRepository.existsByEmail(adminEmail)) {
            log.info("Admin user with email '{}' already exists. Skipping seeding.", adminEmail);
            return;
        }

        Contact admin = new Contact();
        admin.setFirstname(adminFirstname);
        admin.setLastname(adminLastname);
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));

        contactRepository.save(admin);
        log.info("Successfully seeded default Admin user: {}", adminEmail);
    }
}
