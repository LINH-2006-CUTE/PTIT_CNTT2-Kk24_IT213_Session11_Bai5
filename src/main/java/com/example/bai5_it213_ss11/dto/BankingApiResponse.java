package com.example.bai5_it213_ss11.dto;

import lombok.*;
import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class BankingApiResponse {
    private TransactionDetails transactionDetails;
    private String traceId;
    private long latencyMs;
    private BigDecimal cost;
    private String modelUsed;
}