package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.PayoutStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PayoutResponse {
    private String id;
    private String partnerName;
    private BigDecimal amount;
    private PayoutStatus status;
    private LocalDateTime requestedAt;
    private LocalDateTime processedAt;
    private String bankDetailsSnapshot;
    private String notes;
}