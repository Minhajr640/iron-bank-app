package com.backend.banking.utils.transferfunctionality;

import java.time.LocalDateTime;

import lombok.Data;



@Data
public class TransferFormDTO{

    private LocalDateTime dateTimeInitiated;
    private String accountToDebit;
    private String accountToCredit;
    private double transferAmount;
    private boolean confirmed;

    public TransferFormDTO() {
        this.dateTimeInitiated = LocalDateTime.now();
        this.confirmed = false;
    }
}
