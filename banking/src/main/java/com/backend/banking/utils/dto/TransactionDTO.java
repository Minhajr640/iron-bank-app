package com.backend.banking.utils.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDTO {

    private int transactionId;
    private String type;
    private String description;
    private String amount;
    private LocalDateTime date;
    private double newTotalBalance;
    private String status;
    
}
