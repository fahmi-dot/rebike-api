package com.doaibu.rebikeapi.dto.request;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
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
    private int stock;
}
