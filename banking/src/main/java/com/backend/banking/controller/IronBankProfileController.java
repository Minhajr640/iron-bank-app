package com.backend.banking.controller;
import com.backend.banking.model.IronBankProfile;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
// import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.backend.banking.model.AccountForm;
import com.backend.banking.service.IronBankProfileService;
import com.backend.banking.service.OnlineBankingProfileService;
import com.backend.banking.utils.exceptions.PasswordCriteriaException;
import com.backend.banking.utils.exceptions.ProfileAlreadyExistsException;
import com.backend.banking.utils.exceptions.UsernameExistsException;

import jakarta.persistence.EntityNotFoundException;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
public class IronBankProfileController {
    
    private IronBankProfileService irbProfileService;
    private OnlineBankingProfileService olbProfileService;

    public IronBankProfileController(IronBankProfileService irbProfileService, OnlineBankingProfileService olbProfileService) {
        this.irbProfileService = irbProfileService;
        this.olbProfileService = olbProfileService;
    }

    // A method used to create a iron bank profile. Doesn't accept api requests directly,
    //instead called on by account form controller once a valid request is sent.
    // @PostMapping("/ironbank/profile/create")
    public ResponseEntity<IronBankProfile> createIrbProfile(AccountForm accForm) {
        IronBankProfile newBankProfile = irbProfileService.initiateProfileCreation(accForm);
        return new ResponseEntity<>(newBankProfile, HttpStatus.OK);
    }


    //A private endpoint that accepts requests to get profile using id. Helpful for getting customer 
    // profile information to client side once authenticated.
    @GetMapping("/ironbank/profile/{id}")
    public ResponseEntity<IronBankProfile> getProfile(@PathVariable int id) {
        IronBankProfile irbProfile = irbProfileService.getProfileById(id);
        return new ResponseEntity<>(irbProfile, HttpStatus.OK);
    }


    // Method not used
    // @DeleteMapping("/ironbank/profile/{id}")
    // public ResponseEntity<String> deleteProfile(@PathVariable int id) {
    //     String message = irbProfileService.deleteProfileById(id);
    //     return new ResponseEntity<>(message, HttpStatus.OK);
    // }


    // A public endpoint that accepts requests to create an online account for banking customers.
    @PostMapping("/ironbank/onlinebankingprofile/create")
    public ResponseEntity<String> createOnlineBankingProfile(@RequestBody Map<String, String> accountinfo) {
        try{
        String message = "Your account was created successfully.";
        String username = accountinfo.get("username");
        String password = accountinfo.get("password");
        int profileId = Integer.parseInt(accountinfo.get("profileId"));
        String conf = olbProfileService.createProfile(username, password, profileId);
        if(conf.equals("success")){
        return new ResponseEntity<>(message, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Unavailable, Try Again Later.", HttpStatus.BAD_REQUEST);
        }
        } catch(EntityNotFoundException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND); //404
        } catch(PasswordCriteriaException p) {
            return new ResponseEntity<>(p.getMessage(), HttpStatus.PRECONDITION_FAILED); //412
        } catch(UsernameExistsException u) {
            return new ResponseEntity<>(u.getMessage(), HttpStatus.NOT_ACCEPTABLE); // 406
        } catch(ProfileAlreadyExistsException w) {
            return new ResponseEntity<>(w.getMessage(), HttpStatus.CONFLICT); // 409
        }

    }
     
}
