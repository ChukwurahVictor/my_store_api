package com.webster.store.contact.dto;

import com.webster.store.common.validation.StrongPassword;
import com.webster.store.contact.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateContactRequest {
    @NotBlank
    private String firstname;
    private String middleName;
    @NotBlank
    private String lastname;
    @NotBlank @Email
    private String email;
    @NotBlank
    @StrongPassword
    private String password;
    private LocalDate dob;
    private Gender gender;
}
