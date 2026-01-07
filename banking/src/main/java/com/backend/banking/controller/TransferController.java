package com.backend.banking.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.backend.banking.service.TransferService;
import com.backend.banking.utils.transferfunctionality.TransferFormDTO;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class TransferController {

    private TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    // A private endpoint to initiate a transfer between personal accounts which is handled asynchronously. 
    // see more details in TransferService class and the async folder of service layer.
    @PostMapping("/ironbank/transfer/initiate")
    public ResponseEntity<String> initiateTransfer(@RequestBody TransferFormDTO transferForm) {
        try{
            String result = transferService.initiateTransfer(transferForm);
            return ResponseEntity.ok(result);
        } catch(IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch(Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    
}
