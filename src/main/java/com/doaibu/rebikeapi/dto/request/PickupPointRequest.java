package com.doaibu.rebikeapi.dto.request;

import lombok.Data;

@Data
public class PickupPointRequest {
    private String locationName;
    private String address;

    private Double latitude;
    private Double longitude;
}