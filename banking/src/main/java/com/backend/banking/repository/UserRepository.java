package com.backend.banking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.banking.model.IronBankProfile;

@Repository
public interface UserRepository extends JpaRepository< IronBankProfile, Integer>{
    
}
