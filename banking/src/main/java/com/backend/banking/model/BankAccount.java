package com.backend.banking.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;


@Entity
@Data
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "account_type")
@Table(name = "bank_account")
//The discriminator column doesn't need a check for entered values because a row entry in table is made systematically based on codes. 
//This ensures unknown account types are not persisting to the table, however it is safer to implement multiple measures for security.
public abstract class BankAccount {

    @Id
    @GeneratedValue
    private int id;
    
    private double totalBalance;

    private double availableBalance;

    private double pendingDebit;

    private double pendingCredit;

    private LocalDate creationDate;

    private String accountStatus;

    private double annualInterestRate;

    private String accountNumber;

    private double accruedInterest;

    private String routingNumber = "022200044";

    public abstract String deposit(double depositAmount);

    public abstract String withdrawl(double withdrawlAmount);

    public abstract int openAccount(BankAccount bankAccount);

    public abstract int closeAccount(BankAccount bankAccount);


    // Owner of the relationship between BankAccount and IronBankProfile
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private IronBankProfile ironBankProfile;

    @OneToMany(mappedBy ="bankAccount", cascade = CascadeType.ALL)
    private List<Transaction> transactions;

    public BankAccount() {
        this.transactions = new ArrayList<Transaction>();
    }

    public void addTransaction( BankAccount bankAccount, Transaction transaction) {
        List<Transaction> transactionsList = bankAccount.getTransactions();
        transactionsList.add(transaction);
    }
}
