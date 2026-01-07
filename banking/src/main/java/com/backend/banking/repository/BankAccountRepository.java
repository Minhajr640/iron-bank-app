package com.backend.banking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.banking.model.BankAccount;
import com.backend.banking.model.CheckingAccount;
import com.backend.banking.model.IronBankProfile;
import com.backend.banking.model.SavingsAccount;

import jakarta.persistence.LockModeType;


@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Integer>{
    

    public List<BankAccount> findByIronBankProfile(IronBankProfile irbProfile);
    public List<BankAccount> findByIronBankProfileCustomerId(Integer customerId);
    public BankAccount findByAccountNumber(String accountNumber);

    @Query("SELECT ca FROM CheckingAccount ca WHERE ca.ironBankProfile.customerId = :customerId")
    List<CheckingAccount> findCheckingAccountsByCustomerId(@Param("customerId") Integer customerId);

    @Query("SELECT sa FROM SavingsAccount sa WHERE sa.ironBankProfile.customerId = :customerId")
    List<SavingsAccount> findSavingsAccountsByCustomerId(@Param("customerId") Integer customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("Select ba from BankAccount ba WHERE ba.accountNumber = :accountNumber")
    BankAccount findByAccountNumberWithLock(@Param("accountNumber") String accountNumber);
    public static List<BankAccount> findByAccountType(String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findByAccountType'");
    }
}
