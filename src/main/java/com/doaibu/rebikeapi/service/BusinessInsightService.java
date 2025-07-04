package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.response.BusinessRecommendationResponse;
import java.util.List;

public interface BusinessInsightService {
    List<BusinessRecommendationResponse> generateRecommendations();
}