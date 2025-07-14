package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.BikeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BikeResponse {
    private String bikeID;
    private String name;
    private String photoURL;
    private String brand;
    private String plateNumber;
    private int year;
    private String transmissionType;
    private String machineCapacity;
    private BigDecimal weekdayPricePerDay;
    private BigDecimal weekendPricePerDay;
    private BikeStatus status;
}
