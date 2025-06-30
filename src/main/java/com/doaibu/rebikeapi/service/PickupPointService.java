package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.PickupPointRequest;
import com.doaibu.rebikeapi.dto.response.PickupPointResponse;

import java.util.List;

public interface PickupPointService {
    List<PickupPointResponse> getAllPickupPoints();

    PickupPointResponse createPickupPoint(PickupPointRequest request);
    
    PickupPointResponse updatePickupPoint(String id, PickupPointRequest request);

    void deletePickupPoint(String id);
}
