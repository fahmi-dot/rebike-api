package com.doaibu.rebikeapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BusinessRecommendationResponse {
    private String recommendation;
    private String reason;
    private String severity;
}