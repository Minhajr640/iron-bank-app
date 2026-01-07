package com.backend.banking.utils.exceptions;

public class UsernameExistsException extends RuntimeException {
    
    public UsernameExistsException(String message) {
        super(message);
    }
    
}
