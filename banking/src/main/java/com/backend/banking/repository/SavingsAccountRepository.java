package com.backend.banking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import com.backend.banking.model.SavingsAccount;


@Repository
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Integer>{

    public List<SavingsAccount> findAllAccountsByAccountStatus(String accountStatus);    
} 
