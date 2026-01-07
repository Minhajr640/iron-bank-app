package com.backend.banking.controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.backend.banking.model.OnlineBankingProfile;
import com.backend.banking.service.DashboardService;
import com.backend.banking.service.IronBankProfileService;
import com.backend.banking.service.OnlineBankingProfileService;
import com.backend.banking.utils.dto.DashboardRO;
import com.backend.banking.utils.dto.ErrorResponse;
import com.backend.banking.utils.dto.FindProfileDTO;
import com.backend.banking.utils.dto.ProfileDTO;
import com.backend.banking.utils.exceptions.ProfileAlreadyExistsException;
import com.backend.banking.utils.exceptions.ProfileNotFoundException;
import com.backend.banking.utils.security.JwtGenerator;
import com.backend.banking.utils.security.LoginRequestDTO;
import com.backend.banking.utils.security.LoginResponse;



@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class OnlineBankingController {
    
    private OnlineBankingProfileService onlineBankingProfileService;
    private IronBankProfileService ironBankProfileService;
    private JwtGenerator jwtGenerator;
    private DashboardService dashboardService;


    public OnlineBankingController(OnlineBankingProfileService onlineBankingProfileService, JwtGenerator jwtGenerator, 
                                    IronBankProfileService ironBankProfileService, DashboardService dashboardService) {
        this.onlineBankingProfileService = onlineBankingProfileService;
        this.jwtGenerator = jwtGenerator;
        this.ironBankProfileService = ironBankProfileService;
        this.dashboardService = dashboardService;
    }

    //endpoint to authenticate a user and grant a jwtoken. olBankingId is also returned with the token.  
    @PostMapping("/ironbank/onlinebanking/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginRequest) {
        OnlineBankingProfile olbProfile = onlineBankingProfileService
                                            .authenticate(loginRequest.getUsername()
                                            , loginRequest.getPassword());
        if (olbProfile != null) {
            String token = jwtGenerator.generateToken(olbProfile.getOlBankingId());

            LoginResponse loginResponse = new LoginResponse(token, olbProfile.getOlBankingId(), "Login Successful");
            return ResponseEntity.ok(loginResponse);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body("Invalid username or password");
        }
    } 

    //A public endpoint that takes in an object with 3 params to find a IronBank profile for a person. 
    // A IronBank profile is necessary to create an online banking account. 
    @PostMapping("/ironbank/onlinebanking/findprofile")
    public ResponseEntity<?> findProfile(@RequestBody FindProfileDTO findProfileDTO){
        try{
        Integer profileId = ironBankProfileService.getProfileIdToCreateOnlineAccount(findProfileDTO.getAccountNumber(), findProfileDTO.getPhone(), findProfileDTO.getEmail());
            Map<String,Integer> response = new HashMap<>();
            response.put("profileId", profileId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (ProfileNotFoundException n) {
            ErrorResponse error = new ErrorResponse (n.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        } catch (ProfileAlreadyExistsException p) {
            ErrorResponse error = new ErrorResponse (p.getMessage());
            return new ResponseEntity<>(error, HttpStatus.CONFLICT);
        }
    }

    // A private endpoint that accepts requests to get a dashboard with account summaries.
    @GetMapping("/ironbank/onlinebanking/dashboard")
    public ResponseEntity<?> getDashBoard() {
        //Getting the olBanking Id from securitycontext so authenticated users are only able to access their own dashboard.
        Integer olBankingId = (Integer) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        DashboardRO dashboardRO = dashboardService.setDashboardRO(olBankingId);
        return ResponseEntity.ok(dashboardRO);
    }

    // A private endpoint that responds with a DTO which is a representation of a customers personal details such as name, emai, phone.
    // Used for profile dashboard.
    @GetMapping("/ironbank/profilepage")
    public ResponseEntity<ProfileDTO> getProfileData() {
        Integer olBankingId = (Integer) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        ProfileDTO profile = onlineBankingProfileService.getProfileByOLBId(olBankingId);
            return new ResponseEntity<>(profile, HttpStatus.OK);
    }

    // A private endpoint to update email address on file.
    @PatchMapping("/ironbank/profilepage/updateemail/{olBankingId}")
    public ResponseEntity<String> updateEmail(@PathVariable int olBankingId, @RequestBody Map<String, String> newEmail) {
        String message = onlineBankingProfileService.updateEmail(olBankingId, newEmail.get("email"));
        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    // A private endpoint to update phone number on file.
    @PatchMapping("/ironbank/profilepage/updatephone/{olBankingId}")
    public ResponseEntity<String> updatePhone(@PathVariable int olBankingId, @RequestBody Map<String, String> newPhone) {
        String message = onlineBankingProfileService.updatePhone(olBankingId, newPhone.get("phone"));
        return new ResponseEntity<>(message, HttpStatus.OK);
    }

}