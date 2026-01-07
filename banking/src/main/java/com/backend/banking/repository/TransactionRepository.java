package com.backend.banking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import com.backend.banking.model.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    List<Transaction> findByFromAcc(String accountNumber);
    //account to credit
    List<Transaction> findByToAcc(String accountNumber);
    List<Transaction> findByStatus(String status);

    @Query("SELECT t FROM Transaction t WHERE t.bankAccount.accountNumber = :accountNumber ORDER BY t.date DESC")
    List<Transaction> getAllTransactionsByAccount(@Param("accountNumber") String accountNumber);



    
}
