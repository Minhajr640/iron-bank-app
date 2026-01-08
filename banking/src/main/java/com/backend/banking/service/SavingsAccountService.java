package com.backend.banking.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.backend.banking.model.SavingsAccount;
import com.backend.banking.repository.SavingsAccountRepository;
import com.backend.banking.utils.AccountNumberGenerator;


@Service
public class SavingsAccountService {

    private SavingsAccountRepository savingsAccRepo;

    public SavingsAccountService(SavingsAccountRepository savingsAccRepo) {
        this.savingsAccRepo = savingsAccRepo;

    }


    public SavingsAccount getSavingsAccountById(int id) {
        return savingsAccRepo.getReferenceById(id);
    }

    public int closeAccount(SavingsAccount savingsAcc) {
        return savingsAcc.closeAccount(savingsAcc);

    }

    // public int openAccount(SavingsAccount savingsAcc) {
    //     return savingsAcc.openAccount(savingsAcc);
    // }

    public void openAccount(SavingsAccount savingsAccount) {
        savingsAccount.setAccountStatus("open");
        savingsAccount.setAccountNumber(AccountNumberGenerator.generateSavingsAccountNumber());
        savingsAccount.setAvailableBalance(25000.00);
        savingsAccount.setTotalBalance(25000.00);
        savingsAccount.setPendingCredit(0.00);
        savingsAccount.setPendingDebit(0.00);
        savingsAccount.setAccruedInterest(0.00);
        savingsAccount.setCreationDate(LocalDate.now());
        savingsAccount.setAnnualInterestRate(0.05);
        savingsAccount.setTransactions(null);
        savingsAccount.setWithdrawlLimit(0.00);
        savingsAccRepo.save(savingsAccount);
    }

    public List<SavingsAccount> findAllAccounts() {
        return savingsAccRepo.findAll();
    }

    public List<SavingsAccount> findAllOpenAccs(String accountStatus) {
        return savingsAccRepo.findAllAccountsByAccountStatus(accountStatus);
    }

    public List<SavingsAccount> findAllClosedAccs(String accountStatus) {
        return savingsAccRepo.findAllAccountsByAccountStatus(accountStatus);
    }
}
