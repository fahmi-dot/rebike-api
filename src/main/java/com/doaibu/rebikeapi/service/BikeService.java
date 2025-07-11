package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.dto.request.BikeRequest;
import com.doaibu.rebikeapi.dto.response.BikeDetailResponse;
import com.doaibu.rebikeapi.dto.response.BikeResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public interface BikeService {
    BikeResponse addBike(String name, String plateNumber, String brand, int year, String machineCapacity, String transmissionType, BigDecimal weekdayPricePerDay, BigDecimal weekendPricePerDay, MultipartFile file);

    PagedResponse<BikeResponse> findNearbyBikes(double latitude, double longitude, double distanceInMeters, Pageable pageable);

    PagedResponse<BikeResponse> getAllBikes(Pageable pageable, String search, BigDecimal maxPrice, String transmissionType);

    PagedResponse<BikeResponse> getAllAvailableBikes(Pageable pageable);

    PagedResponse<BikeResponse> getAllMyBikes(Pageable pageable);

    BikeDetailResponse getBikeById(String id);

    BikeResponse updateBike(String id, String name, String plateNumber, String brand, int year, String machineCapacity, String transmissionType, BigDecimal weekdayPricePerDay, BigDecimal weekendPricePerDay, MultipartFile file);

    BikeResponse updateBikeStatus(String bikeId, BikeStatus status);

    void deleteBike(String id);
}
