package com.doaibu.rebikeapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawableBalanceResponse {
    private BigDecimal totalRevenue;
    private BigDecimal platformFee;
    private BigDecimal netRevenue;
    private BigDecimal totalWithdrawn;
    private BigDecimal pendingWithdrawal;
    private BigDecimal withdrawableAmount;
}