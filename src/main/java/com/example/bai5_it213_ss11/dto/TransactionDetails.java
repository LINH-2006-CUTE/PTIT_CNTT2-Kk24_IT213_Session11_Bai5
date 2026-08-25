package com.example.bai5_it213_ss11.dto;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class TransactionDetails {
    private String sender;
    private String receiver;
    private String bankCode;
    private Double amount;
    private String description;
    private String status;
}