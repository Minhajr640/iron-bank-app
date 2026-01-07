package com.backend.banking.utils.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileDTO {
    
    private String fName;
    private String lName;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private String userName;
    private String password;
    private LocalDate customerSince;


}
