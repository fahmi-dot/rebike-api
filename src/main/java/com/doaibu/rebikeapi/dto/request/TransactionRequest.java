package com.doaibu.rebikeapi.dto.request;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class TransactionRequest {
    private String bikeID;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String pickupPointId;
}