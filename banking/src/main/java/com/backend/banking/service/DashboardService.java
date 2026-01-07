package com.backend.banking.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.backend.banking.model.CheckingAccount;
import com.backend.banking.model.IronBankProfile;
import com.backend.banking.model.OnlineBankingProfile;
import com.backend.banking.model.SavingsAccount;
import com.backend.banking.utils.dto.CheckingAccountDTO;
import com.backend.banking.utils.dto.DashboardRO;
import com.backend.banking.utils.dto.SavingsAccountDTO;


@Service
public class DashboardService {

    private OnlineBankingProfileService olbService;
    private BankAccountService bankAccService;

    public DashboardService(OnlineBankingProfileService olbService, BankAccountService bankAccService) {
        this.olbService = olbService;
        this.bankAccService =bankAccService;
    }

    //test function
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    //A return object meant to be sent back to the client side. 
    public DashboardRO setDashboardRO(Integer olBankingId) {
        OnlineBankingProfile olbProfile = olbService.findById(olBankingId);
        IronBankProfile irbProfile = olbProfile.getIronBankProfile();
        int customerId = irbProfile.getCustomerId();

        String fname = capitalize(irbProfile.getFName());
        String lname = capitalize(irbProfile.getLName());
        String fullName = fname+" "+lname;

        DashboardRO dashboardRO = new DashboardRO();
        dashboardRO.setName(fullName);
        dashboardRO.setUsername(olbProfile.getUsername());
 
            List<CheckingAccount> checkingAccounts = bankAccService.getCheckingAccountsByCustomerId(customerId);
            dashboardRO.setCheckingAccounts(checkingAccounts.stream()
            .map(this::convertToCheckingAccountDTO)
            .collect(Collectors.toList())
            );
        
        

            List<SavingsAccount> savingsAccounts = bankAccService.getSavingsAccountsByCustomerid(customerId);
            dashboardRO.setSavingsAccounts(savingsAccounts.stream()
            .map(this::convertToSavingsAccountDTO)
            .collect(Collectors.toList())
            );

        return dashboardRO;
    }


    // Meant to package the account objects into a dto to be transferred to the client side. 
    private CheckingAccountDTO convertToCheckingAccountDTO(CheckingAccount checkingAccount) {
        CheckingAccountDTO checkingDTO = new CheckingAccountDTO();
        checkingDTO.setAccountId(checkingAccount.getId());
        checkingDTO.setAccountNumber(checkingAccount.getAccountNumber());
        checkingDTO.setAvailableBalance(checkingAccount.getAvailableBalance());
        checkingDTO.setTotalBalance(checkingAccount.getTotalBalance());
        checkingDTO.setPendingCredit(checkingAccount.getPendingCredit());
        checkingDTO.setPendingDebit(checkingAccount.getPendingDebit());
        checkingDTO.setAccountStatus(checkingAccount.getAccountStatus());
        checkingDTO.setCreationDate(checkingAccount.getCreationDate());
        checkingDTO.setOverdraftLimit(checkingAccount.getOverdraftLimit());
        return checkingDTO;
    }
    private SavingsAccountDTO convertToSavingsAccountDTO(SavingsAccount savingsAccount) {
        SavingsAccountDTO savingsDTO = new SavingsAccountDTO();
        savingsDTO.setAccountId(savingsAccount.getId());
        savingsDTO.setAccountNumber(savingsAccount.getAccountNumber());
        savingsDTO.setAvailableBalance(savingsAccount.getAvailableBalance());
        savingsDTO.setTotalBalance(savingsAccount.getTotalBalance());
        savingsDTO.setPendingCredit(savingsAccount.getPendingCredit());
        savingsDTO.setPendingDebit(savingsAccount.getPendingDebit());
        savingsDTO.setAccountStatus(savingsAccount.getAccountStatus());
        savingsDTO.setCreationDate(savingsAccount.getCreationDate());
        savingsDTO.setAnnualInterestRate(savingsAccount.getAnnualInterestRate());
        savingsDTO.setAccruedInterest(savingsAccount.getAccruedInterest());
        return savingsDTO;
    }
}
