package com.doaibu.rebikeapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FinancialSummaryResponse {
    private BigDecimal totalRevenue;
    private Integer totalPendingTransactions;
    private Integer totalConfirmedTransactions;
    private Integer totalInProgressTransactions;
    private Integer totalCompletedTransactions;
}