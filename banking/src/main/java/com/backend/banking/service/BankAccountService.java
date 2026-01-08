package com.backend.banking.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.backend.banking.model.BankAccount;
import com.backend.banking.model.CheckingAccount;
import com.backend.banking.model.IronBankProfile;
import com.backend.banking.model.SavingsAccount;
import com.backend.banking.model.Transaction;
import com.backend.banking.repository.BankAccountRepository;
import com.backend.banking.repository.TransactionRepository;
import com.backend.banking.utils.BankAccountFactory;
import com.backend.banking.utils.dto.TransactionDTO;


@Service
public class BankAccountService {

    private BankAccountRepository bankAccRepo;
    private CheckingAccountService checkingAccService;
    private SavingsAccountService savingsAccService;
    private IronBankProfileService ironBankProfileService;
    private TransactionRepository transactionRepo;

    
    public BankAccountService(BankAccountRepository bankAccRepo, 
                                CheckingAccountService checkingAccService, 
                                SavingsAccountService savingsAccService,
                                IronBankProfileService ironBankProfileService,
                                TransactionRepository transactionRepo
                                ) 
    {
        this.bankAccRepo = bankAccRepo;
        this.checkingAccService = checkingAccService;
        this.savingsAccService = savingsAccService;
        this.ironBankProfileService = ironBankProfileService;
        this.transactionRepo = transactionRepo;

    }

    //Get account by id
    public BankAccount getAccountByBankAccountId(int id) {
        BankAccount account = bankAccRepo.getReferenceById(id);
        if(account instanceof CheckingAccount) {
            return checkingAccService.getCheckingAccountById(id);
        } else if(account instanceof SavingsAccount) {
            return savingsAccService.getSavingsAccountById(id);
        } 
        return null;
    }

    /*
     @params : accountCode - to know which account type to create. 
                customerId - to connect the account to requestors profile.
        Method submits accCode to BankAccountFactory class which returns either 'checking' 
        or 'savings account based on code.'
        Polymorphism is used to capture the returned object from factory. 
        After factory returns an object, the fields are initialized by the accounts respective child class.
        //(See utils -> BankAccountFactory.java)
     */
    public int openBankAccount(int accCode, int customerId) {
        IronBankProfile irbProfile = ironBankProfileService.getProfileById(customerId);
        BankAccount newAccount = BankAccountFactory.addAccount(accCode);   
        bankAccRepo.save(newAccount);
        newAccount.setIronBankProfile(irbProfile);
        if(newAccount instanceof CheckingAccount) {
            checkingAccService.openAccount((CheckingAccount) newAccount);

        } else if(newAccount instanceof SavingsAccount) {
            savingsAccService.openAccount((SavingsAccount) newAccount);
        }
        return 1;
    }

    //Get all accounts for customer. Used for dashboard.
    public List<BankAccount> getAllAccountsByCustomerId(Integer customerId) {
        return bankAccRepo.findByIronBankProfileCustomerId(customerId);
    }

    //Get list of transactions for an account 
    public List<TransactionDTO> getAllTransactionsByAccount(String accountNumber) {
        List<Transaction> transactions = transactionRepo.getAllTransactionsByAccount(accountNumber);
            return transactions.stream()
            .map(transaction -> new TransactionDTO(
                    transaction.getId(),
                    transaction.getType(),
                    transaction.getDescription(),
                    String.valueOf(transaction.getAmount()),
                    transaction.getDate(),
                    transaction.getNewTotalBalance(),
                    transaction.getStatus()
            ))
            .collect(Collectors.toList());
    }





























    public List<CheckingAccount> getCheckingAccountsByCustomerId(Integer customerId) {
        return bankAccRepo.findCheckingAccountsByCustomerId(customerId);
    }


    public List<SavingsAccount> getSavingsAccountsByCustomerid(Integer customerId) {
        return bankAccRepo.findSavingsAccountsByCustomerId(customerId);
    }

    public boolean hasCheckingAccount(Integer customerId) {
        return !getCheckingAccountsByCustomerId(customerId).isEmpty();
    }

    public boolean hasSavingsAccount(Integer customerId) {
        return !getSavingsAccountsByCustomerid(customerId).isEmpty();
    }











    //methods for admin dashboard
    //find all closed accounts
    //find all open savings accounts 
    public List<SavingsAccount> findAllOpenSavingsAccounts(String accStatus) {
        return savingsAccService.findAllOpenAccs(accStatus);
    }

    //find all closed savings accountss
    public List<SavingsAccount> findAllClosedSavingsAccounts(String accStatus) {
        return savingsAccService.findAllOpenAccs(accStatus);
    }

    //close checking account
    public int closeCheckingAccount(CheckingAccount checkingAccount) {
        return checkingAccService.closeAccount(checkingAccount);
    }

    //close savings account
    public int closeSavingsAccount(SavingsAccount savingsAccount) {
        return savingsAccService.closeAccount(savingsAccount);
    }

        public List<BankAccount> findAllBankAccounts() {
        return bankAccRepo.findAll();
    }

    public List<CheckingAccount> findAllCheckingAccounts()  {
        return checkingAccService.findAllAccounts();
    }

    public List<SavingsAccount> findAllSavingsAccounts()  {
        return savingsAccService.findAllAccounts();
    }

}
