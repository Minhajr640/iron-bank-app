package com.backend.banking.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Data;
import lombok.EqualsAndHashCode;


// A child class for bank account that represents "savings" type
@Entity
@Data
@EqualsAndHashCode(callSuper=false)
@DiscriminatorValue("savings")
public class SavingsAccount extends BankAccount{

 

    private double withdrawlLimit;
    private int accruedInterestDays;


    @Override
    public String deposit(double depositAmount) {
        setAvailableBalance(getAvailableBalance() + depositAmount);
        return "Success";
    }

    @Override
    public String withdrawl(double withdrawlAmount) {
        setAvailableBalance(getAvailableBalance() - withdrawlAmount);
        return "Success";
    }



    @Override
    public int openAccount(BankAccount savingsAccount) {
        if(savingsAccount instanceof BankAccount) {             //double check bankaccount is savings class
            savingsAccount.setAccountStatus( "Open.");
        return 1;
        } else {
            return 2;
        }

    }

    @Override
    public int closeAccount(BankAccount savingsAccount) {
        
            if(savingsAccount.getAvailableBalance() == 0) {
        savingsAccount.setAccountStatus("Closed.");
            return 1;
        } else {
            return  2;
        }
        
    }
}
