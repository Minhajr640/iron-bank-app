package com.backend.banking.utils.security;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor

public class LoginResponse {
    
    private String jwtToken;
    private int olBankingId;
    private String message;

}
