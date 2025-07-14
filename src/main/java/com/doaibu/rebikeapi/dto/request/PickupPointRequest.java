package com.doaibu.rebikeapi.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PickupPointRequest {
    private String locationName;
    private String address;

    private Double latitude;
    private Double longitude;
}