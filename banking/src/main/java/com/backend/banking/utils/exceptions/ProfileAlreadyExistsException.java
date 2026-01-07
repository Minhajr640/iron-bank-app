package com.backend.banking.utils.exceptions;

public class ProfileAlreadyExistsException extends RuntimeException{
    
    public ProfileAlreadyExistsException(String message) {
        super(message);
    }
}
