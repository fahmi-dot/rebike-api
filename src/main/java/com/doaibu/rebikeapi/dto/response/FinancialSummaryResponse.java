package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class FinancialSummaryResponse {
    private BigDecimal totalRevenue;
    private Integer totalPendingTransactions;
    private Integer totalConfirmedTransactions;
    private Integer totalInProgressTransactions;
    private Integer totalCompletedTransactions;
}