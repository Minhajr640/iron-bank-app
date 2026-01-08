package com.backend.banking.model;


import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;



@Entity
@Data
public class Transaction {


    @Id
    @GeneratedValue
    private int id;
    private String type;    //(debit/credit)
    private double amount;    
    private String description;
    private String fromAcc;
    private String toAcc;
    private LocalDateTime date;
    private String status;
    private double newTotalBalance;

    //owner of the relationship between transaction table and bankaccount
    @ManyToOne
    @JoinColumn(name="bank_account_id")
    private BankAccount bankAccount;


}
