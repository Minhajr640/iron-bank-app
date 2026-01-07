package com.backend.banking.service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import com.backend.banking.model.AccountForm;
import com.backend.banking.repository.AccountFormRepository;
import com.backend.banking.utils.IdentityCheck;
import com.backend.banking.utils.exceptions.GeneralException;
import com.backend.banking.utils.exceptions.InputErrorException;


/*Does not actually create a profile but validates customer information such as age and runs background check(using idCheck) */
@Service
public class AccountFormService {

    private final AccountFormRepository accountFormRepository;
    private final IdentityCheck idCheck;

    public AccountFormService(AccountFormRepository accountFormRepository, IdentityCheck idCheck) {
        this.accountFormRepository = accountFormRepository;
        this.idCheck = idCheck;
    }

    //validate form values
    public AccountForm validateAccountForm(AccountForm accForm) throws InputErrorException {
        String fName = accForm.getFName();
        String lName = accForm.getLName();
        LocalDate birthDate = accForm.getBirthDate();
        String phone = accForm.getPhone();
        String email = accForm.getEmail();
        int dLicense = accForm.getDLicense();
        String dlFname = accForm.getDlFname();
        String dlLname = accForm.getDlLname();
        LocalDate dlDob = accForm.getDlDob();
        LocalDate dlExpirationDate = accForm.getDlExpirationDate();
        boolean signed =accForm.isSigned();
        

        
        if(fName == null || fName.isBlank()) {
            throw new InputErrorException("Field Invalid: fName");
        } else {
            accForm.setFName(fName.trim().toLowerCase());
        }

        if(lName == null || lName.isBlank()) {
            throw new InputErrorException("Field Invalid: lName");
        } else {
            accForm.setLName(lName.trim().toLowerCase());
        }

        if(birthDate == null) {
            throw new InputErrorException("Field Invalid: birthDate");
        } else {
            accForm.setBirthDate(birthDate);
        }

        if(String.valueOf(phone).length() < 10) {
            throw new InputErrorException("Field Invalid: phone");
        } else {
            accForm.setPhone(phone);
        }

        if(email == null || email.isBlank()) {
            throw new InputErrorException("Field Invalid: email");
        } else {
            accForm.setEmail(email);
        }

        if(String.valueOf(dLicense).length() < 9) {
            throw new InputErrorException("Field Invalid: dLicense");
        } else {
            accForm.setDLicense(dLicense);
        }

        if(dlFname == null || dlFname.isBlank()) {
            throw new InputErrorException("Field Invalid: dlFname");
        } else {
            accForm.setDlFname(dlFname);
        }

        if(dlLname == null || dlLname.isBlank()) {
            throw new InputErrorException("Field Invalid: dlLname");
        } else {
            accForm.setDlLname(dlLname);
        }

        if(dlDob == null) {
            throw new InputErrorException("Field Invalid: dlDob");
        } else {
            accForm.setDlDob(dlDob);
        }

        if(dlExpirationDate == null) {
            throw new InputErrorException("Field Invalid: dlExpirationDate ");
        } else {
            accForm.setDlExpirationDate(dlExpirationDate);
        }

        if(signed == false) {
            throw new InputErrorException("Signature is required");
        }

        return accForm;
    }

    //save accountform
    public String submitAccForm(AccountForm accForm) throws GeneralException {
        try{
            validateAccountForm(accForm);
            idCheck.verifyidentity(accForm);
            accForm.setCreatedAt(LocalDateTime.now());
            
            accountFormRepository.save(accForm);
            return "success";
        } catch (GeneralException e) {
            return e.getMessage();
        }

    }
}
