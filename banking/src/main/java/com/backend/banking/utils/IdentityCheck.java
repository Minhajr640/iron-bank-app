package com.backend.banking.utils;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import com.backend.banking.model.AccountForm;


// A class meant to imitate a background check.
@Service
public class IdentityCheck {
    public void verifyidentity(AccountForm accForm) {
        LocalDate bd = accForm.getBirthDate();
        LocalDate eyAgo = LocalDate.now().minusYears(18);

        if(bd.isAfter(eyAgo)) {
            accForm.setApproved(false);
            return;
        } else {
            if(!bd.equals(accForm.getDlDob()) ||
                !accForm.getDlFname().equals(accForm.getFName()) ||
                !accForm.getDlLname().equals(accForm.getDlLname()) ||
                accForm.getDlExpirationDate().isBefore(LocalDate.now())
            ) {
            accForm.setApproved(false);
            return;
            } else {
                accForm.setApproved(true);
            }
        }
    }
}
