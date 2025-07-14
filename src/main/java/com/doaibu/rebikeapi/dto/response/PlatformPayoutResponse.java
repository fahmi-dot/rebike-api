package com.doaibu.rebikeapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlatformPayoutResponse {
    private String id;
    private BigDecimal amount;
    private LocalDateTime payoutDate;
    private String notes;
    private String adminUsername;
}