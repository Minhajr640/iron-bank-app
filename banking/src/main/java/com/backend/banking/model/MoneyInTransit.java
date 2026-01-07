package com.backend.banking.model;

import java.time.LocalDateTime;

import lombok.Data;


@Data
public class MoneyInTransit {

    private double amount;
    private String fromAccount;
    private String toAccount;
    private LocalDateTime time;
    private String status; //(either "in transit" or "delivered")

    public MoneyInTransit(double amount, String fromAccount, String toAccount){
        this.amount = amount;
        this.fromAccount= fromAccount;
        this.toAccount = toAccount;
        this.time = LocalDateTime.now();
        this.status = "In Transit";
    }
    
}
