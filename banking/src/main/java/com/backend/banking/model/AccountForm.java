package com.backend.banking.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class AccountForm {

    @Id
    @GeneratedValue 
    private int formId;

    private String fName;
    private String lName;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private int dLicense;
    private String dlFname;
    private String dlLname;
    private LocalDate dlDob;
    private LocalDate dlExpirationDate;
    private LocalDateTime createdAt;
    private boolean signed;
    private boolean approved;
}
