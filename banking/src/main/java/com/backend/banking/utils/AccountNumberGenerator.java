package com.backend.banking.utils;

import java.util.Random;



public class AccountNumberGenerator {

    private static final Random random = new Random();
    private static final String checkingStartingNumber = "4000";
    private static final String savingsStartingNumber = "5000";


    public static String generateCheckingAccountNumber() {
        StringBuilder accountNumber = new StringBuilder(checkingStartingNumber);
        for(int i=0; i<5; i++) {
            
            accountNumber.append(random.nextInt(10));
        }
        return accountNumber.toString();
    }

    public static String generateSavingsAccountNumber() {
        StringBuilder accountNumber = new StringBuilder(savingsStartingNumber);
        for(int i=0; i<5; i++) {
            
            accountNumber.append(random.nextInt(10));
        }
        return accountNumber.toString();
    }
    
}
