package com.backend.banking.controller;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.backend.banking.service.BankAccountService;
import com.backend.banking.utils.dto.AccountRequestDTO;
import com.backend.banking.utils.dto.TransactionDTO;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class BankAccountController {
    
    private BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    // A private endpoint that accepts requests to create a new financial bank account entity.
    // Can be used to create either a checking or savings type. 
    // (See more details in BankAccount service layer openBankAccount method).
    @PostMapping("/ironbank/accounts/new")
    public ResponseEntity<String> openAccount(@RequestBody AccountRequestDTO accCodeAndId) {
        try {
        int accCode = accCodeAndId.getAccountCode();
        int customerId = accCodeAndId.getCustomerId();
        int operationCode = bankAccountService.openBankAccount(accCode, customerId);
        if(operationCode == 1) {
            return new ResponseEntity<> ("Account SuccessFully Opened", HttpStatus.OK);
        }
        return new ResponseEntity<> ("Account Opening failed", HttpStatus.BAD_REQUEST);
    } catch (Exception e) {
        return new ResponseEntity<> ("Error: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
    }

    //A private endpoint that accepts requests to obtain a list of transactions for an account.
    @GetMapping("/ironbank/accounts/transactions/{accountNumber}")
    public ResponseEntity<List<TransactionDTO>> getTransactionsList(@PathVariable String accountNumber) {
        System.out.println("account Number " + accountNumber);
        System.out.println(bankAccountService.getAllTransactionsByAccount(accountNumber));
        return new ResponseEntity<>(bankAccountService.getAllTransactionsByAccount(accountNumber), HttpStatus.OK);
    }

  
    



}
