package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.dto.request.BikeRequest;
import com.doaibu.rebikeapi.dto.response.BikeDetailResponse;
import com.doaibu.rebikeapi.dto.response.BikeResponse;

import java.util.List;

public interface BikeService {
    BikeResponse addBike(BikeRequest request);

    List<BikeResponse> getAllBikes();

    BikeDetailResponse getBikeById(String id);

    BikeResponse updateBike(String id, BikeRequest request);

    void deleteBike(String id);

    BikeResponse updateBikeStatus(String bikeId, BikeStatus status);
}
