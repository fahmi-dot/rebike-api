package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BusinessRecommendationResponse {
    private String recommendation;
    private String reason;
    private String severity;
}