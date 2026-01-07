package com.backend.banking.utils.exceptions;

public class InputErrorException extends RuntimeException{
    
    public InputErrorException(String message) {
        super(message);
    }
}
