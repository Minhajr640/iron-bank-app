package com.backend.banking.model;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Data;




@Entity
@Data
public class OnlineBankingProfile{


    @Id
    @GeneratedValue
    int olBankingId;
    String username;
    String password;
    String olBankingAccStatus;

    //owner of the relationship between onlinebankingprofile and ironbankprofile
    @OneToOne
    @JoinColumn(name= "irbprofileid", nullable = false, unique = true)
    private IronBankProfile ironBankProfile;
}
