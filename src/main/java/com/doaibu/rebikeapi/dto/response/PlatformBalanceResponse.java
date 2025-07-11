package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class PlatformBalanceResponse {
    private BigDecimal totalPlatformRevenue;
    private BigDecimal totalPlatformWithdrawals;
    private BigDecimal currentBalance;
}