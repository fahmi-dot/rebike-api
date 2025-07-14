package com.doaibu.rebikeapi.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BikeRequest {
    private String name;
    private String photoURL;
    private String plateNumber;
    private String brand;
    private int year;
    private String machineCapacity;
    private String transmissionType;
    private BigDecimal weekdayPricePerDay;
    private BigDecimal weekendPricePerDay;
}
