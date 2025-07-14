package com.doaibu.rebikeapi.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartnerDetailUpdateRequest {
    private String locationName;
    private Double latitude;
    private Double longitude;
}
