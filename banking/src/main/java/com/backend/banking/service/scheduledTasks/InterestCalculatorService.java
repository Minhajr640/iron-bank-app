package com.backend.banking.service.scheduledTasks;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.backend.banking.model.SavingsAccount;
import com.backend.banking.repository.BankAccountRepository;
import com.backend.banking.service.SavingsAccountService;
import com.backend.banking.service.TransferService;
import com.backend.banking.utils.IronBankAccount;
import com.backend.banking.utils.transferfunctionality.TransferFormDTO;

@Component
public class InterestCalculatorService {

    @Autowired
    private SavingsAccountService savingsAccService;
    @Autowired
    private BankAccountRepository bankAccRepo;
    @Autowired
    IronBankAccount ironBankAcc;
    @Autowired
    TransferService transferService;
    

    @Scheduled(cron = "0 */2 * * * *")
    public void interestAccruer() {
        System.out.println("Interest calc runing");

        List<SavingsAccount> savingsAccounts = savingsAccService.findAllOpenAccs("open");
        
        if(!savingsAccounts.isEmpty()) {
            for(SavingsAccount savingsAcc : savingsAccounts) {
                int accruedInterestDays = savingsAcc.getAccruedInterestDays();
                if(savingsAcc.getAccountStatus().equals("open")) {
                    accrueInterest(savingsAcc);
                    //savingsAcc.setAccruedInterestDays(accruedInterestDays + 1);       
                }
                if(accruedInterestDays >= 30) {
                    addInterest(savingsAcc);
                    //This method checks is it has been over 30 days since accounts interest
                        // was added to balance. If it has it calls .addInterest() which transfers their
                        //accrued interest to their available balance account.
                        //Meant to only run when interest accrues every 24 hours not 2 minutes.
                }
            }
        } else {
            return;
        }
    }

    private void accrueInterest(SavingsAccount savingsAcc) {
            double accBalance = savingsAcc.getAvailableBalance();
            double annualRate = savingsAcc.getAnnualInterestRate();

            double twoMinuteInterest = ((((accBalance * annualRate) / 365) / 24)/30);

            double currentAccrued = savingsAcc.getAccruedInterest();
            savingsAcc.setAccruedInterest(currentAccrued + twoMinuteInterest);

            bankAccRepo.save(savingsAcc);
        
    }

    public void addInterest(SavingsAccount savingsAcc) {
        double accruedInterest = savingsAcc.getAccruedInterest();
        TransferFormDTO transferForm = new TransferFormDTO();
        transferForm.setAccountToCredit(savingsAcc.getAccountNumber());
        transferForm.setAccountToDebit(ironBankAcc.getAccountNumber());
        transferForm.setTransferAmount(accruedInterest);
        transferForm.setConfirmed(true);
        try{
            transferService.initiateTransfer(transferForm);

        } catch (Exception e) {
            return;
        }
    }
    
}
