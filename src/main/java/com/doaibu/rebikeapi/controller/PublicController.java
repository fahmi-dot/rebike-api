package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.response.BikeDetailResponse;
import com.doaibu.rebikeapi.dto.response.BikeResponse;
import com.doaibu.rebikeapi.dto.response.PickupPointResponse;
import com.doaibu.rebikeapi.service.BikeService;
import com.doaibu.rebikeapi.service.PickupPointService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(Endpoint.PUBLIC)
@RequiredArgsConstructor
public class PublicController {

    private final PickupPointService pickupPointService;
    private final BikeService bikeService;

    @GetMapping("/pickup-points")
    public ResponseEntity<?> getAllPickupPoints() {
        List<PickupPointResponse> pickupPointResponse = pickupPointService.getAllPickupPoints();

        return ResponseUtil.response(
                HttpStatus.OK,
                "All pickup points retrieved successfully",
                pickupPointResponse);
    }

    @GetMapping("/bikes")
    public ResponseEntity<?> getAllBikes() {
        List<BikeResponse> bikeResponses = bikeService.getAllBikes();
        return ResponseUtil.response(HttpStatus.OK, "All bikes retrieved successfully", bikeResponses);
    }

    @GetMapping("/bike/{bikeId}")
    public ResponseEntity<?> getBikeById(@PathVariable String bikeId) {
        BikeDetailResponse bikeDetailResponse = bikeService.getBikeById(bikeId);
        return ResponseUtil.response(HttpStatus.OK, "Bike retrieved successfully", bikeDetailResponse);
    }

}
