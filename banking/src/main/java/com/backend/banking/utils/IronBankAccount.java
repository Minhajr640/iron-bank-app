package com.backend.banking.utils;

import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@Getter
@Setter
public class IronBankAccount {

    private final String accountNumber = "4000088888";
    private final String accType = "checking";
}
