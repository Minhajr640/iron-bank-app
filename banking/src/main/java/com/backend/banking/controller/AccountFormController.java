package com.backend.banking.controller;

import java.util.HashMap;
import java.util.Map;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.backend.banking.model.AccountForm;
import com.backend.banking.model.IronBankProfile;
import com.backend.banking.service.AccountFormService;
import com.backend.banking.service.IronBankProfileService;
import com.backend.banking.utils.exceptions.GeneralException;
import com.backend.banking.utils.exceptions.InputErrorException;



/* Account forms are seperated from IronBankProfile so every submitted account form including rejected ones do not become customer profiles. */
@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class AccountFormController {

    @Autowired
    AccountFormService accountFormService;
    IronBankProfileService ironBankProfileService;

    public AccountFormController(AccountFormService accountFormService, IronBankProfileService ironBankProfileService) {
        this.accountFormService = accountFormService;
        this.ironBankProfileService = ironBankProfileService;
    }

    // A public endpoint that accepts requests to submit a form to create a new profile with IronBank
    @PostMapping("/ironbank/submitform")
    public ResponseEntity<Map<String, Object>> submitForm(@RequestBody AccountForm accForm) throws GeneralException, InputErrorException {

        Map<String, Object> response = new HashMap<>();
        try {
        String isSuccess = accountFormService.submitAccForm(accForm);

        if(!isSuccess.equals("success")) {
            response.put("message", "Form Submission failed");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } 
        IronBankProfile irbProfile = ironBankProfileService.initiateProfileCreation(accForm);
        response.put("message", "Profile Created Successfully");
        response.put("profileId", irbProfile.getCustomerId());
        return ResponseEntity.ok(response);

        }catch (InputErrorException e) {
            response.put("message", e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_CONTENT); //422
        } catch (GeneralException g) {
            response.put("message", g.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_ACCEPTABLE); //406
        }
    }
}



    

    

