package com.backend.banking.utils.dto;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.Data;

@Component
@Data
public class DashboardRO {

    private String name;
    private String username;
    private List<CheckingAccountDTO> checkingAccounts;
    private List<SavingsAccountDTO> savingsAccounts;

}
