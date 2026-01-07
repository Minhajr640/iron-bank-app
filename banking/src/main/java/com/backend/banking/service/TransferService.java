package com.backend.banking.service;

import java.time.LocalDateTime;


import org.springframework.stereotype.Service;

import com.backend.banking.model.BankAccount;
import com.backend.banking.model.Transaction;
import com.backend.banking.repository.BankAccountRepository;
import com.backend.banking.repository.TransactionRepository;
import com.backend.banking.service.async.AsyncProcessCredit;
import com.backend.banking.utils.transferfunctionality.TransferFormDTO;

import jakarta.transaction.Transactional;

@Service
public class TransferService {

    private BankAccountRepository bankAccRepo;
    private TransactionRepository transactionRepo;
    private AsyncProcessCredit asyncProcessCredit;

    // private TransferFormDTO transferForm;

    public TransferService(BankAccountRepository bankAccRepo, TransactionRepository transactionRepo, AsyncProcessCredit asyncProcessCredit ) {
        this.transactionRepo=transactionRepo;
        this.bankAccRepo=bankAccRepo;
        this.asyncProcessCredit = asyncProcessCredit;
    }


    /*The first step in transfer process meant to put the transfer amount on hold on the debit side.
    Runs checks before initiating the transfer such as available balance of the account to be debited and 
    if the account exists.
    */
    @Transactional
    public String initiateTransfer(TransferFormDTO transferForm) throws Exception {

        //debit account checks
        if(!transferForm.isConfirmed()) {
            throw new IllegalArgumentException("Transfer not confirmed.");
        }

        if(transferForm.getTransferAmount() <= 0) {
            throw new IllegalArgumentException("Enter a valid transfer amount.");
        }

        BankAccount accToDebit = bankAccRepo.findByAccountNumberWithLock(transferForm.getAccountToDebit());

        if(!"open".equalsIgnoreCase(accToDebit.getAccountStatus())) {
            throw new IllegalArgumentException("Account to debit from is not open.");
        }

        if(accToDebit.getAvailableBalance()<transferForm.getTransferAmount()) {
            throw new IllegalArgumentException("Insufficient funds to complete transfer.");
        }

        //credit account checks
        BankAccount accToCredit = bankAccRepo.findByAccountNumber(transferForm.getAccountToCredit());

        if(!"open".equalsIgnoreCase(accToCredit.getAccountStatus())) {
            throw new IllegalArgumentException("Account to credit is not open.");
        }

        accToDebit.setPendingDebit( accToDebit.getPendingDebit() + transferForm.getTransferAmount());
        accToDebit.setAvailableBalance(accToDebit.getTotalBalance()-accToDebit.getPendingDebit());
        accToDebit.setTotalBalance(accToDebit.getTotalBalance()+accToDebit.getPendingCredit()-accToDebit.getPendingDebit());
        bankAccRepo.save(accToDebit);

        Transaction debitTransaction = new Transaction();
        debitTransaction.setType("debit");
        debitTransaction.setAmount(String.valueOf(transferForm.getTransferAmount()));
        debitTransaction.setDescription("Transfer to " + transferForm.getAccountToCredit()+" via online banking.");
        debitTransaction.setFromAcc(transferForm.getAccountToDebit());
        debitTransaction.setToAcc(transferForm.getAccountToCredit());
        debitTransaction.setDate(LocalDateTime.now());
        debitTransaction.setStatus("pending");
        debitTransaction.setBankAccount(accToDebit);
        debitTransaction.setNewTotalBalance(accToDebit.getTotalBalance());
        transactionRepo.save(debitTransaction);

        asyncProcessCredit.processCreditSide(transferForm);
        return "Request submitted successfully";
    }
    }



