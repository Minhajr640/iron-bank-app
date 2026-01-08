package com.backend.banking.service.async;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.backend.banking.model.BankAccount;
import com.backend.banking.model.Transaction;
import com.backend.banking.repository.BankAccountRepository;
import com.backend.banking.repository.TransactionRepository;
import com.backend.banking.utils.transferfunctionality.TransferFormDTO;

import jakarta.transaction.Transactional;


/* Final part of the transfer process. Main purpose is to actually withdraw the transfer amount
from the account to be debited and deposit the money to the account to be credited. */
@Service
public class AsyncProcessTransfer {

    TransactionRepository transactionRepo;
    BankAccountRepository bankAccRepo;

    public AsyncProcessTransfer(TransactionRepository transactionRepo, BankAccountRepository bankAccRepo) {
        this.transactionRepo = transactionRepo;
        this.bankAccRepo = bankAccRepo;
    }


    @Async
    @Transactional
    public CompletableFuture<Void> processTransfer(TransferFormDTO transferForm) {
        try{
             // making the thread sleep to show the transaction pending for project demo. 
            Thread.sleep(15000);
            BankAccount accToDebit = bankAccRepo.findByAccountNumberWithLock(transferForm.getAccountToDebit());
            BankAccount accToCredit = bankAccRepo.findByAccountNumberWithLock(transferForm.getAccountToCredit());
            
            if(accToDebit == null || accToCredit == null) {
                return CompletableFuture.completedFuture(null);
            }


            double transferAmount= transferForm.getTransferAmount();

            if(accToDebit.getPendingDebit()<transferAmount) {
                return CompletableFuture.completedFuture(null);
            }

            //Concept of moneyInTransit was not used in the final version of project but saved for future projects.
            //MoneyInTransit moneyInTransit = new MoneyInTransit( transferAmount, transferForm.getAccountToDebit(), transferForm.getAccountToCredit());

            accToDebit.setPendingDebit(accToDebit.getPendingDebit()-transferAmount);
            //accToDebit.setTotalBalance(accToDebit.getTotalBalance()-moneyInTransit.getAmount());
            accToDebit.setAvailableBalance(accToDebit.getTotalBalance() - accToDebit.getPendingDebit());

            accToCredit.setPendingCredit(accToCredit.getPendingCredit()-transferAmount);
            accToCredit.setAvailableBalance(accToCredit.getTotalBalance()-accToCredit.getPendingCredit());

            bankAccRepo.save(accToDebit);
            bankAccRepo.save(accToCredit);

            List<Transaction> debitTransactions = transactionRepo.findByFromAcc(transferForm.getAccountToDebit()); //////////
            List<Transaction> creditTransactions = transactionRepo.findByToAcc(transferForm.getAccountToCredit());///////////



            //stream operation first looks for the transfer in the pending transaction list
            //and if it finds the transaction, stream changes transactions status to 'completed' and saves it.
            debitTransactions.stream()
            .filter(t -> "pending".equals(t.getStatus())
            && "debit".equals(t.getType())
            && transferForm.getAccountToCredit().equals(t.getToAcc()))
            .findFirst()
            .ifPresent(t -> {
                t.setStatus("completed");
                transactionRepo.save(t);
            });

            creditTransactions.stream()
            .filter(t -> "pending".equals(t.getStatus())
            && "credit".equals(t.getType())
            && transferForm.getAccountToDebit().equals(t.getFromAcc()))
            .findFirst()
            .ifPresent(t -> {
                t.setStatus("completed");
                transactionRepo.save(t);
            });
        } catch(Exception e) {
            e.printStackTrace();
        }
        return CompletableFuture.completedFuture(null);
    }
    
}
