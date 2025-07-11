package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PickupPointResponse {
    private String pickupPointID;
    private String locationName;
    private String address;

    private Double latitude;
    private Double longitude;
}