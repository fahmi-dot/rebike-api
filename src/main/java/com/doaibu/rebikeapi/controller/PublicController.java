package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.response.BikeDetailResponse;
import com.doaibu.rebikeapi.dto.response.BikeResponse;
import com.doaibu.rebikeapi.dto.response.PickupPointResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.service.BikeService;
import com.doaibu.rebikeapi.service.CloudinaryService;
import com.doaibu.rebikeapi.service.MidtransService;
import com.doaibu.rebikeapi.service.PickupPointService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(Endpoint.PUBLIC)
@RequiredArgsConstructor
public class PublicController {

    private final PickupPointService pickupPointService;
    private final BikeService bikeService;
    private final MidtransService midtransService;

    @GetMapping("/pickup-points")
    public ResponseEntity<?> getAllPickupPoints() {
        List<PickupPointResponse> response = pickupPointService.getAllPickupPoints();
        return ResponseUtil.response(
                HttpStatus.OK,
                "All pickup points retrieved successfully",
                response);
    }

    @GetMapping("/bikes")
    public ResponseEntity<?> getAllBikes(@RequestParam(required = false, defaultValue = "0") int page,
                                         @RequestParam(required = false, defaultValue = "10") int size,
                                         @RequestParam(required = false, defaultValue = "name") String sortBy,
                                         @RequestParam(required = false, defaultValue = "asc") String sortDirection) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection.equalsIgnoreCase("asc") ?
                Sort.Direction.ASC : Sort.Direction.DESC, sortBy));

        PagedResponse<BikeResponse> response = bikeService.getAllBikes(pageable);
        return ResponseUtil.response(
                HttpStatus.OK,
                "All bikes retrieved successfully",
                response);
    }

    @GetMapping("/bike/{bikeId}")
    public ResponseEntity<?> getBikeById(@PathVariable String bikeId) {
        BikeDetailResponse response = bikeService.getBikeById(bikeId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Bike retrieved successfully",
                response);
    }

    @PostMapping("/notification")
    public ResponseEntity<String> handleWebhook(@RequestBody Map<String, Object> payload) {
        midtransService.handleWebhook(payload);
        return ResponseEntity.ok("Notification sent successfully");
    }

    private final CloudinaryService cloudinaryService;

    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;

    @PostMapping("/bike-photo")
    public ResponseEntity<String> uploadBikePhoto(@RequestParam MultipartFile file) {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new CustomException.BadRequestException("File size exceeds 2MB limit.");
        }

        String fileName = file.getOriginalFilename();
        if (!fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg") && !fileName.endsWith(".png")) {
            throw new CustomException.BadRequestException("Only JPG/PNG files are allowed.");
        }

        String url = cloudinaryService.uploadFile(file, "bikes");
        return ResponseEntity.ok(url);
    }
}
