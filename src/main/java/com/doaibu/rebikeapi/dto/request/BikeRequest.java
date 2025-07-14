package com.doaibu.rebikeapi.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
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
