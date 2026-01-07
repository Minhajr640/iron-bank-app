package com.backend.banking.utils.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FindProfileDTO {

    private String accountNumber;
    private String phone;
    private String email;
    
}
