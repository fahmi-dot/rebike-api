package com.doaibu.rebikeapi.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfferRequest {
    private String bikeId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal offeredPrice;
    private String pickupAddress;
    private Double longitude;
    private Double latitude;
}
