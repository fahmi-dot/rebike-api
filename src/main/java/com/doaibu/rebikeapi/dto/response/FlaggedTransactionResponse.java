package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class FlaggedTransactionResponse {
    private String transactionId;
    private String customerName;
    private String bikeName;
    private LocalDateTime transactionDate;
    private BigDecimal totalCost;
    private String reason;
}