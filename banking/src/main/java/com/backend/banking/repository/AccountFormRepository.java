package com.backend.banking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.banking.model.AccountForm;



@Repository
public interface AccountFormRepository extends JpaRepository<AccountForm, Integer> {

    
}
