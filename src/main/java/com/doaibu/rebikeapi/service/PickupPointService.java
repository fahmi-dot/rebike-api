package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.response.PickupPointResponse;

import java.util.List;

public interface PickupPointService {
    List<PickupPointResponse> getAllPickupPoints();
}
