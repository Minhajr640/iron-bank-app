package com.backend.banking.utils.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class CheckingAccountDTO {
    private int accountId;
    private String accountNumber;
    private double availableBalance;
    private double totalBalance;
    private double pendingCredit;
    private double pendingDebit;
    private String accountStatus;
    private LocalDate creationDate;
    private double overdraftLimit;
    
}
