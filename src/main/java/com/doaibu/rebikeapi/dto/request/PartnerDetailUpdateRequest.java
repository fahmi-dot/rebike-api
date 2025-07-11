package com.doaibu.rebikeapi.dto.request;

import lombok.Getter;

@Getter
public class PartnerDetailUpdateRequest {
    private String locationName;
    private Double latitude;
    private Double longitude;
}
