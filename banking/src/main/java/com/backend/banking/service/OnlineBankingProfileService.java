package com.backend.banking.service;



import org.springframework.stereotype.Service;

import com.backend.banking.model.IronBankProfile;
import com.backend.banking.model.OnlineBankingProfile;
import com.backend.banking.repository.OnlineBankingProfileRepository;
import com.backend.banking.utils.dto.ProfileDTO;
import com.backend.banking.utils.exceptions.PasswordCriteriaException;
import com.backend.banking.utils.exceptions.ProfileAlreadyExistsException;
import com.backend.banking.utils.exceptions.UsernameExistsException;

import jakarta.persistence.EntityNotFoundException;


@Service
public class OnlineBankingProfileService {

    private  OnlineBankingProfileRepository onlineBankingProfileRepository;
    private  IronBankProfileService ironBankProfileService;

    public OnlineBankingProfileService(OnlineBankingProfileRepository onlineBankingProfileRepository, IronBankProfileService ironBankProfileService) {
        this.onlineBankingProfileRepository = onlineBankingProfileRepository;
        this.ironBankProfileService = ironBankProfileService;
    }

    // 
    public String createProfile(String username, String password, int profileId) 
    throws UsernameExistsException, EntityNotFoundException, PasswordCriteriaException, ProfileAlreadyExistsException
    {
        IronBankProfile irbProfile = ironBankProfileService.getProfileById(profileId);
        OnlineBankingProfile exisitingOlb = irbProfile.getOnlineBankingProfile();
        boolean existingUsername = onlineBankingProfileRepository.existsByUsername(username);
        if(existingUsername) {throw new UsernameExistsException("Username already exists.");}
        if(password.length()< 3) {throw new PasswordCriteriaException("Password should be 3 characters or more.");}
        if(exisitingOlb != null) {throw new ProfileAlreadyExistsException("You already have an account");}
            OnlineBankingProfile newOlbProfile = new OnlineBankingProfile();
            newOlbProfile.setIronBankProfile(irbProfile);
            newOlbProfile.setUsername(username);
            newOlbProfile.setPassword(password);
            newOlbProfile.setOlBankingAccStatus("Active");
            onlineBankingProfileRepository.save(newOlbProfile);
            return "success";
    }
    

    public OnlineBankingProfile findById(int id) {
        return onlineBankingProfileRepository.findById(id);
    }

    public OnlineBankingProfile findByUserName(String userName) {
        return onlineBankingProfileRepository.findByUsername(userName);
    }

    public void deleteById(int id) {
        onlineBankingProfileRepository.deleteById(id);
    }


    //login method
    public int login(String username, String password) {
        OnlineBankingProfile profile = findByUserName(username);
        if (profile != null && profile.getPassword().equals(password)) {
            return profile.getOlBankingId();
        }
        return 2;
    }

    
    public OnlineBankingProfile authenticate(String username, String password) { 
        OnlineBankingProfile profile = findByUserName(username);
        if (profile != null && profile.getPassword().equals(password)) {
            return profile;
        }
        return null;
    }

    public ProfileDTO getProfileByOLBId(int olBankingId) {
        OnlineBankingProfile olbProfile = onlineBankingProfileRepository.getReferenceById(olBankingId);
        IronBankProfile irbProfile = olbProfile.getIronBankProfile();
        ProfileDTO profile = new ProfileDTO();
        profile.setFName(irbProfile.getFName());
        profile.setLName(irbProfile.getLName());
        profile.setBirthDate(irbProfile.getBirthDate());
        profile.setPhone(irbProfile.getPhone());
        profile.setEmail(irbProfile.getEmail());
        profile.setCustomerSince(irbProfile.getCustomerSince());
        profile.setUserName(olbProfile.getUsername());
        profile.setPassword(olbProfile.getPassword());

        return profile;
    }

    public String updateEmail(int olBankingId, String newEmail) {
        OnlineBankingProfile olbProfile = onlineBankingProfileRepository.getReferenceById(olBankingId);
        int irbCustomerId = olbProfile.getIronBankProfile().getCustomerId();
        String message = ironBankProfileService.updateEmail(irbCustomerId, newEmail);
        return message;
    }

    public String updatePhone(int olBankingId, String newPhone) {
        OnlineBankingProfile olbProfile = onlineBankingProfileRepository.getReferenceById(olBankingId);
        int irbCustomerId = olbProfile.getIronBankProfile().getCustomerId();
        String message = ironBankProfileService.updateEmail(irbCustomerId, newPhone);
        return message;
    }


}
