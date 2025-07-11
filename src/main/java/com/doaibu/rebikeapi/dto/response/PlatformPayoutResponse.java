package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PlatformPayoutResponse {
    private String id;
    private BigDecimal amount;
    private LocalDateTime payoutDate;
    private String notes;
    private String adminUsername;
}