package com.backend.banking.utils;

import com.backend.banking.model.BankAccount;
import com.backend.banking.model.CheckingAccount;
import com.backend.banking.model.SavingsAccount;



//creational for bankaccount object whose purpose is to return a type of account
public class BankAccountFactory {
    
    public static BankAccount addAccount(int accCode) {

        if(accCode == 505) {
             return new CheckingAccount();
                
        } else if(accCode == 606) {
            return new SavingsAccount();
        }
        return null;
    }
}
