package com.doaibu.rebikeapi.dto.request;

import lombok.Data;

@Data
public class PartnerDetailUpdateRequest {
    private String locationName;
    private Double latitude;
    private Double longitude;
}
