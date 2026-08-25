package com.example.bai5_it213_ss11.controller;

import com.example.bai5_it213_ss11.dto.BankingApiResponse;
import com.example.bai5_it213_ss11.dto.BankingTransferRequest;
import com.example.bai5_it213_ss11.service.BankingAgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/banking")
@RequiredArgsConstructor
public class BankingAgentController {

    private final BankingAgentService bankingAgentService;

    @PostMapping("/process")
    public ResponseEntity<BankingApiResponse> processTransaction(@RequestBody BankingTransferRequest request) {
        BankingApiResponse response = bankingAgentService.processBankingRequest(request);
        return ResponseEntity.ok(response);
    }
}