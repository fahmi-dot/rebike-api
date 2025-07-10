package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.PickupPointRequest;
import com.doaibu.rebikeapi.dto.response.PickupPointResponse;

import java.util.List;

public interface PickupPointService {
    PickupPointResponse createPickupPoint(PickupPointRequest request);

    List<PickupPointResponse> getAllPickupPoints();

    PickupPointResponse updatePickupPoint(String id, PickupPointRequest request);

    void deletePickupPoint(String id);

    PickupPointResponse createPartnerPickupPoint(PickupPointRequest request);
    List<PickupPointResponse> getPickupPointsForPartner();
}
