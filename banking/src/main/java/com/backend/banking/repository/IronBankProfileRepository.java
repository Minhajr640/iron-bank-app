package com.backend.banking.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.banking.model.IronBankProfile;

@Repository
public interface IronBankProfileRepository extends JpaRepository<IronBankProfile,Integer> {
    
@Query("SELECT DISTINCT p.customerId FROM IronBankProfile p JOIN p.bankAccounts b WHERE b.accountNumber = :accountNumber AND p.phone = :phone AND p.email = :email")
Integer findCustomerIdByAccountDetails(@Param("accountNumber") String accountNumber, @Param("phone") String phone, @Param("email") String email);

@Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM IronBankProfile p WHERE p.fName = :fName AND p.lName = :lName AND p.birthDate = :birthDate")
boolean existsByFNameAndLNameAndBirthDate(@Param("fName") String fName, @Param("lName") String lName, @Param("birthDate") LocalDate birthDate);

}



