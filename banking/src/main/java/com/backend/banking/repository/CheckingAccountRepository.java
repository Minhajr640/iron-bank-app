package com.backend.banking.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import com.backend.banking.model.CheckingAccount;


@Repository
public interface CheckingAccountRepository extends JpaRepository<CheckingAccount, Integer>{

    CheckingAccount getCheckingAccountByAccountNumber(String accountNumber);


} 
