package com.doaibu.rebikeapi.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequest {
    private String bikeID;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private double pickupLatitude;
    private double pickupLongitude;
    private String pickupAddress;
}