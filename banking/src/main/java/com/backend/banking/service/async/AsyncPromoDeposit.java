package com.backend.banking.service.async;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.backend.banking.model.CheckingAccount;
import com.backend.banking.model.Transaction;
import com.backend.banking.repository.CheckingAccountRepository;

import jakarta.transaction.Transactional;


//A class meant to add a deposit transaction to checking account for testing purposes.
@Transactional
@Service
public class AsyncPromoDeposit {
    
    private CheckingAccountRepository checkingAccRepo;

    public AsyncPromoDeposit(CheckingAccountRepository checkingAccRepo) {
        this.checkingAccRepo = checkingAccRepo;
    }

    @Async
    public void promoDeposit(double depositAmount, String accountNumber) {
        CheckingAccount account = checkingAccRepo.getCheckingAccountByAccountNumber(accountNumber);
        account.deposit(500.00);
        Transaction transaction = new Transaction();
        transaction.setType("credit");
        transaction.setDescription("Promo deposit");
        transaction.setFromAcc("bank");
        transaction.setToAcc(accountNumber);
        transaction.setDate(LocalDateTime.now());
        transaction.setStatus("completed");
        transaction.setNewTotalBalance(account.getTotalBalance());
        account.addTransaction(account, transaction);
    }
}
