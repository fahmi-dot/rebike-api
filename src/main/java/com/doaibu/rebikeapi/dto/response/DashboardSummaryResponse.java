package com.doaibu.rebikeapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardSummaryResponse {
    private long totalUsers;
    private long totalPartners;
    private long totalTransactions;
    private BigDecimal platformRevenue;
    private ChartData userGrowth;
    private ChartData partnerGrowth;

    @Data
    @Builder
    public static class ChartData {
        private List<String> labels;
        private List<Long> data;
    }
}