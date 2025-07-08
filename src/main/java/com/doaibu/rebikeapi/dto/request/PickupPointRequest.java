package com.doaibu.rebikeapi.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PickupPointRequest {
    private String locationName;
    private String address;

    private Double latitude;
    private Double longitude;
}