package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminPartnerResponse {
    private String id;
    private String name;
    private String email;
    private String locationName;
    private int totalBikes;
    private boolean isVerified;
}