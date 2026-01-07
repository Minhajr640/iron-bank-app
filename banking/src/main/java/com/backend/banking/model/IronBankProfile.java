package com.backend.banking.model;

import java.time.LocalDate;
import java.util.List;

//import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
//import jakarta.persistence.OneToOne;
import lombok.Data;

@Entity
@Data
public class IronBankProfile {


    //@OneToOne(mappedBy = "ironBankProfile", cascade = CascadeType.ALL)
    //private OnlineBankingProfile onlineBankingProfile;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int customerId;
    private String fName;
    private String lName;
    private String email;
    private String phone;
    private LocalDate birthDate;
    private LocalDate customerSince;
    private int totalBalance;
    private String accList;
    private int dlNumber;
    private String dlFname;
    private String dlLname;
    private LocalDate dlBday;
    private LocalDate dlExpirationDate;

    @OneToMany(mappedBy = "ironBankProfile")
    private List<BankAccount> bankAccounts;

    @OneToOne(mappedBy = "ironBankProfile")
    private OnlineBankingProfile onlineBankingProfile;

}