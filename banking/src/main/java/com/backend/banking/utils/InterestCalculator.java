package com.backend.banking.utils;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.backend.banking.model.BankAccount;
import com.backend.banking.model.SavingsAccount;
import com.backend.banking.repository.BankAccountRepository;

@Component
public class InterestCalculator {


    private BankAccountRepository bankAccrepo;

    @Scheduled(cron = "0 0 0 * * *")
    public void interestAccruer() {
        
        List<BankAccount> savingsAccounts = BankAccountRepository.findByAccountType("savings");

        for(BankAccount savingsAcc : savingsAccounts) {
            if(savingsAcc.getAccountStatus().equals("open")) {
                accrueInterest(savingsAcc);
            }
        }
    }

    private void accrueInterest(BankAccount savingsAcc) {
        if(savingsAcc instanceof SavingsAccount) {
            double accBalance = savingsAcc.getAvailableBalance();
            double annualRate = savingsAcc.getAnnualInterestRate();

            double dailyInterest = (accBalance * annualRate) / 365;

            double currentAccrued = savingsAcc.getAccruedInterest();
            savingsAcc.setAccruedInterest(currentAccrued + dailyInterest);

            bankAccrepo.save(savingsAcc);
        }
    }



    
}
