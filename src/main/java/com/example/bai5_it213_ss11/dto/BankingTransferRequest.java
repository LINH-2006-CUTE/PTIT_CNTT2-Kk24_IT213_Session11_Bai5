package com.example.bai5_it213_ss11.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class BankingTransferRequest {
    private String message;
    private String userId;
    private String department;
}