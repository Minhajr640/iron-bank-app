package com.backend.banking.service.async;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.backend.banking.model.BankAccount;
//import com.backend.banking.model.MoneyInTransit;
import com.backend.banking.model.Transaction;
import com.backend.banking.repository.BankAccountRepository;
import com.backend.banking.repository.TransactionRepository;
import com.backend.banking.utils.transferfunctionality.TransferFormDTO;
import jakarta.transaction.Transactional;


/*  This class is meant to represent the second step in the transfer process. Main purpose is to post the transfer 
 on the account to be credited as a pending transaction.*/
@Service
public class AsyncProcessCredit{

    TransactionRepository transactionRepo;
    BankAccountRepository bankAccRepo;
    AsyncProcessTransfer asyncProcessTransfer;

    public AsyncProcessCredit(TransactionRepository transactionRepo, BankAccountRepository bankAccRepo, AsyncProcessTransfer asyncProcessTransfer) {
        this.transactionRepo = transactionRepo;
        this.bankAccRepo = bankAccRepo;
        this.asyncProcessTransfer=asyncProcessTransfer;
    }   

        @Async
        @Transactional
        public CompletableFuture<Void> processCreditSide(TransferFormDTO transferForm) {
        try{
        BankAccount accToCredit = bankAccRepo.findByAccountNumber(transferForm.getAccountToCredit());
        if(accToCredit == null) {
            return CompletableFuture.completedFuture(null);
        }

        accToCredit.setPendingCredit( accToCredit.getPendingCredit() + transferForm.getTransferAmount());
        accToCredit.setTotalBalance(accToCredit.getTotalBalance() + transferForm.getTransferAmount());
        bankAccRepo.save(accToCredit);

        Transaction creditTransaction = new Transaction();
        creditTransaction.setType("credit");
        creditTransaction.setAmount(String.valueOf(transferForm.getTransferAmount()));
        creditTransaction.setDescription("Transfer from " + transferForm.getAccountToDebit()+" via online banking.");
        creditTransaction.setFromAcc(transferForm.getAccountToDebit());
        creditTransaction.setToAcc(transferForm.getAccountToCredit());
        creditTransaction.setDate(LocalDateTime.now());
        creditTransaction.setStatus("pending");
        creditTransaction.setBankAccount(accToCredit);
        creditTransaction.setNewTotalBalance(accToCredit.getTotalBalance());
        transactionRepo.save(creditTransaction); 

        asyncProcessTransfer.processTransfer(transferForm);
        } catch (Exception e) {
        e.getMessage();
        }
        return CompletableFuture.completedFuture(null);
    }

}