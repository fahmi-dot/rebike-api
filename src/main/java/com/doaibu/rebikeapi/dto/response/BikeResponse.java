package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class BikeResponse {
    private String bikeID;
    private String name;
    private String photoURL;
    private String brand;
    private BigDecimal weekdayPricePerDay;
}
