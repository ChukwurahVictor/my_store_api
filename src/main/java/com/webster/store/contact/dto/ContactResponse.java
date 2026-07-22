package com.webster.store.contact.dto;

import com.webster.store.contact.Contact;
import com.webster.store.contact.Gender;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class ContactResponse {
    private UUID id;
    private String firstname;
    private String middleName;
    private String lastname;
    private String email;
    private LocalDate dob;
    private Gender gender;
    private Instant createdAt;
    private Instant updatedAt;

    public static ContactResponse from(Contact c) {
        ContactResponse r = new ContactResponse();
        r.setId(c.getId());
        r.setFirstname(c.getFirstname());
        r.setMiddleName(c.getMiddleName());
        r.setLastname(c.getLastname());
        r.setEmail(c.getEmail());
        r.setDob(c.getDob());
        r.setGender(c.getGender());
        r.setCreatedAt(c.getCreatedAt());
        r.setUpdatedAt(c.getUpdatedAt());
        return r;
    }
}
