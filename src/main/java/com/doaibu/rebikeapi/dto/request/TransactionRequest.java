package com.doaibu.rebikeapi.dto.request;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class TransactionRequest {
    private String bikeID;
    private LocalDate startDate;
    private LocalDate endDate;
    private String pickupPointID;
}
