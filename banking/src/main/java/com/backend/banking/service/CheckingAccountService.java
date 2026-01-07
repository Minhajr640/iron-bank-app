package com.backend.banking.service;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import com.backend.banking.model.CheckingAccount;
import com.backend.banking.repository.CheckingAccountRepository;
import com.backend.banking.service.async.AsyncPromoDeposit;
import com.backend.banking.utils.AccountNumberGenerator;

import jakarta.transaction.Transactional;


//A service class for checking account. Not often used in the final version.
@Service
public class CheckingAccountService {

    private CheckingAccountRepository checkingAccRepo;
    private AsyncPromoDeposit asyncPromoDeposit;

    public CheckingAccountService(CheckingAccountRepository checkingAccRepo, AsyncPromoDeposit asyncPromoDeposit) {
        this.checkingAccRepo = checkingAccRepo;
        this.asyncPromoDeposit=asyncPromoDeposit;
    }


    public CheckingAccount getCheckingAccountById(int id) {
        return checkingAccRepo.getReferenceById(id);
    }

    public int closeAccount(CheckingAccount checkingAcc) {
        return checkingAcc.closeAccount(checkingAcc);

    }

    @Transactional
    public void openAccount(CheckingAccount checkingAccount) {
        checkingAccount.setAccountStatus("open");
        checkingAccount.setAccountNumber(AccountNumberGenerator.generateCheckingAccountNumber());
        checkingAccount.setAvailableBalance(0.00);
        checkingAccount.setTotalBalance(0.00);
        checkingAccount.setPendingCredit(0.00);
        checkingAccount.setPendingDebit(0.00);
        checkingAccount.setAccruedInterest(0.00);
        checkingAccount.setCreationDate(LocalDate.now());
        checkingAccount.setAnnualInterestRate(0.00);
        checkingAccount.setAlertLimit(0.00);
        checkingAccount.setOverdraftLimit(0.00);
        checkingAccRepo.save(checkingAccount);
        checkingAccRepo.flush(); //save the account to database immidiately before running async function
        asyncPromoDeposit.promoDeposit(500.00, checkingAccount.getAccountNumber());
    }

    public List<CheckingAccount> findAllAccounts() {
        return checkingAccRepo.findAll();
    }
}
