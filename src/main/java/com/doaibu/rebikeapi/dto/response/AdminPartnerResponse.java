package com.doaibu.rebikeapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminPartnerResponse {
    private String id;
    private String name;
    private String email;
    private String locationName;
    private int totalBikes;
    private boolean isVerified;

    public AdminPartnerResponse(String id, String name, String email, String locationName, Integer totalBikes, boolean isVerified) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.locationName = locationName;
        this.totalBikes = (totalBikes != null) ? totalBikes : 0;
        this.isVerified = isVerified;
    }
}