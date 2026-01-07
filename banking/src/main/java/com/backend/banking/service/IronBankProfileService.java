package com.backend.banking.service;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.backend.banking.model.AccountForm;
import com.backend.banking.model.IronBankProfile;
import com.backend.banking.model.OnlineBankingProfile;
import com.backend.banking.repository.IronBankProfileRepository;
import com.backend.banking.utils.exceptions.GeneralException;
import com.backend.banking.utils.exceptions.ProfileAlreadyExistsException;
import com.backend.banking.utils.exceptions.ProfileNotFoundException;

import jakarta.persistence.EntityNotFoundException;

@Service
public class IronBankProfileService {

    @Autowired
    private final IronBankProfileRepository ironBankProfileRepository;
    public IronBankProfileService(IronBankProfileRepository ironBankProfileRepository) {
        this.ironBankProfileRepository = ironBankProfileRepository;
    }

    private IronBankProfile createBankProfile(AccountForm accForm) {

        boolean customerExists = ironBankProfileRepository.existsByFNameAndLNameAndBirthDate(accForm.getFName(),
                                                                            accForm.getLName(), accForm.getBirthDate());

        if(customerExists == false ) {
            IronBankProfile newProfile = new IronBankProfile();

            newProfile.setFName(accForm.getFName());
            newProfile.setLName(accForm.getLName());
            newProfile.setBirthDate(accForm.getBirthDate());
            newProfile.setCustomerSince(LocalDate.now());
            newProfile.setEmail(accForm.getEmail());
            newProfile.setPhone(accForm.getPhone());
            newProfile.setDlNumber(accForm.getDLicense());
            newProfile.setDlFname(accForm.getDlFname());
            newProfile.setDlLname(accForm.getDlLname());
            newProfile.setDlBday(accForm.getDlDob());
            newProfile.setDlExpirationDate(accForm.getDlExpirationDate());
            newProfile.setTotalBalance(0);
            newProfile.setAccList("Placeholder for acclist");

            ironBankProfileRepository.save(newProfile);

            return newProfile;
        } else {
            throw new GeneralException("There was an issue. Please call customer service.");
        }
    }   
    
    //Method to create ironbankprofile
    public IronBankProfile initiateProfileCreation(AccountForm accForm) {
        return createBankProfile(accForm);
    }

    public IronBankProfile getProfileById(int id) throws EntityNotFoundException{
        return ironBankProfileRepository.getReferenceById(id);
    }

    public String deleteProfileById(int id) {
        ironBankProfileRepository.deleteById((Integer) id);
        return "Deleted";
    }
   
    /*Find profileID with BankAccount Number, Phone Number, and email.
    The purpose of this method is to find the customerId that should be the FK with the onlineBankAccount table.
    */
    public int getProfileIdToCreateOnlineAccount(String accountNumber, String phone, String email) throws ProfileAlreadyExistsException, ProfileNotFoundException {
        Integer profileId = ironBankProfileRepository.findCustomerIdByAccountDetails(accountNumber, phone, email);
        if(profileId == null) {
            throw new ProfileNotFoundException("Profile Not found.Please call customer service.");
        }
        IronBankProfile irBankProfile = ironBankProfileRepository.getReferenceById(profileId);
        OnlineBankingProfile oBankingProfile = irBankProfile.getOnlineBankingProfile();
        if(oBankingProfile != null) {
            throw new ProfileAlreadyExistsException("You already have a online account");
        }
        return profileId;
     }
    
    public String updateEmail(int customerId, String newEmail) {
        try {
        IronBankProfile irbProfile = ironBankProfileRepository.getReferenceById(customerId);
        irbProfile.setEmail(newEmail);
        return "Successfully Updated";
        } catch (NullPointerException e){
            return "Update Failed";
        }
    }

    public String updatePhone(int customerId, String newPhone) {
        try {
        IronBankProfile irbProfile = ironBankProfileRepository.getReferenceById(customerId);
        irbProfile.setPhone(newPhone);
        return "Successfully Updated";
        } catch (NullPointerException e){
            return "Update Failed";
        }
    }

}
