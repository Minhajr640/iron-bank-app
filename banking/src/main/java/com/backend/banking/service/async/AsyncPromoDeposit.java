package com.backend.banking.service.async;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.backend.banking.service.TransferService;
import com.backend.banking.utils.IronBankAccount;
import com.backend.banking.utils.transferfunctionality.TransferFormDTO;

import jakarta.transaction.Transactional;


//A class meant to add a deposit transaction to checking account for testing purposes.
@Service
public class AsyncPromoDeposit {
    
    @Autowired
    private TransferService transferService;

    @Autowired
    IronBankAccount ironBankAcc;

    public AsyncPromoDeposit(TransferService transferService) {
        this.transferService = transferService;

    }

    @Async
    @Transactional
    public void promoDeposit(double depositAmount, String accountNumber) {
        TransferFormDTO transferForm = new TransferFormDTO();
        transferForm.setAccountToCredit(accountNumber);
        transferForm.setAccountToDebit(ironBankAcc.getAccountNumber());
        transferForm.setTransferAmount(depositAmount);
        transferForm.setConfirmed(true);
        try{
        transferService.initiateTransfer(transferForm);
        } catch (Exception e) {
            return;
        }
    }
}
