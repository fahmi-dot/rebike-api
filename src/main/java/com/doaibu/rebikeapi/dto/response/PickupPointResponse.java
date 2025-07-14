package com.doaibu.rebikeapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PickupPointResponse {
    private String pickupPointID;
    private String locationName;
    private String address;
    private Double latitude;
    private Double longitude;
}