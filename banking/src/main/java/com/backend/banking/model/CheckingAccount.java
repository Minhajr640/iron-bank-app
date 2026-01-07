package com.backend.banking.model;


import java.util.List;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Data;
import lombok.EqualsAndHashCode;



// A child class for bank account that represents "checking" type
@Entity
@Data
@EqualsAndHashCode(callSuper=false)
@DiscriminatorValue("checking")
public class CheckingAccount extends BankAccount {
    

    private double alertLimit;
    private double overdraftLimit;
    
    @Override
    public String deposit(double depositAmount) {
        setAvailableBalance(getAvailableBalance() + depositAmount);
        setTotalBalance(getTotalBalance() + depositAmount);
        return "Success";
    }

    @Override
    public String withdrawl(double withdrawlAmount) {
        setAvailableBalance(getAvailableBalance() - withdrawlAmount);
        return "Success";
    }


    @Override
    public int openAccount(BankAccount checkingAccount) {
        if(checkingAccount instanceof CheckingAccount) {
            checkingAccount.setAccountStatus("open");        //double check bankaccount is checking class
        return 1;
        } else {
            return 2;
        }
    }

    @Override
    public int closeAccount(BankAccount checkingAccount) {
        if(checkingAccount.getAvailableBalance()== 0.00) {
        checkingAccount.setAccountStatus("closed");
            return 1;
        } else {
            return 2;
        }
    }

    public void addTransaction( BankAccount bankAccount, Transaction transaction) {
        List<Transaction> transactionsList = bankAccount.getTransactions();
        transactionsList.add(transaction);
    }
}
