package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.BikeRequest;
import com.doaibu.rebikeapi.dto.request.PartnerDetailUpdateRequest;
import com.doaibu.rebikeapi.dto.request.PartnerUpdateRequest;
import com.doaibu.rebikeapi.dto.response.BikeDetailResponse;
import com.doaibu.rebikeapi.dto.response.BikeResponse;
import com.doaibu.rebikeapi.dto.response.PartnerDetailResponse;
import com.doaibu.rebikeapi.dto.response.TransactionDetailResponse;
import com.doaibu.rebikeapi.service.BikeService;
import com.doaibu.rebikeapi.service.PartnerService;
import com.doaibu.rebikeapi.service.TransactionService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(Endpoint.PARTNER)
@RequiredArgsConstructor
public class PartnerController {

    private final BikeService bikeService;
    private final PartnerService partnerService;
    private final TransactionService transactionService;

    @PutMapping("/profile")
    public ResponseEntity<?> updatePartnerProfile(@RequestBody PartnerDetailUpdateRequest request) {
        partnerService.updatePartnerProfile(request);

        return ResponseUtil.response(
                HttpStatus.OK,
                "Profile updated successfully",
                null);
    }

    @GetMapping("/bank-info")
    public ResponseEntity<?> getBankInformation() {
        PartnerDetailResponse response = partnerService.getBankInformation();

        return ResponseUtil.response(
                HttpStatus.OK,
                "Bank information retrieved successfully",
                response);
    }

    @PutMapping("/bank-info")
    public ResponseEntity<?> updateBankInformation(@RequestBody PartnerUpdateRequest request) {
        partnerService.updateBankInformation(request);

        return ResponseUtil.response(
                HttpStatus.OK,
                "Bank information updated successfully",
                null);
    }

    @PostMapping("/bikes")
    public ResponseEntity<?> addBike(@RequestBody BikeRequest bikeRequest) {
        BikeResponse response = bikeService.addBike(bikeRequest);

        return ResponseUtil.response(
                HttpStatus.CREATED,
                "Bike added successfully",
                response);
    }

    @GetMapping("/bikes")
    public ResponseEntity<?> getAllBikes() {
        List<BikeResponse> response = bikeService.getAllBikes();

        return ResponseUtil.response(
                HttpStatus.OK,
                "All bikes retrieved successfully",
                response);
    }

    @GetMapping("/bikes/{bikeId}")
    public ResponseEntity<?> getBikeById(@PathVariable String bikeId) {
        BikeDetailResponse response = bikeService.getBikeById(bikeId);

        return ResponseUtil.response(
                HttpStatus.OK,
                "Bike retrieved successfully",
                response);
    }

    @PutMapping("/bikes/{bikeId}")
    public ResponseEntity<?> updateBike(@PathVariable String bikeId, @RequestBody BikeRequest bikeRequest) {
        BikeResponse response = bikeService.updateBike(bikeId, bikeRequest);

        return ResponseUtil.response(
                HttpStatus.OK,
                "Bike updated successfully",
                response);
    }

    @DeleteMapping("/bikes/{bikeId}")
    public ResponseEntity<?> deleteBike(@PathVariable String bikeId) {
        bikeService.deleteBike(bikeId);

        return ResponseUtil.response(
                HttpStatus.OK,
                "Bike deleted successfully",
                null);
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> getTransactions() {
        List<TransactionDetailResponse> response = transactionService.getTransactionsForPartner();

        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner transactions retrieved successfully",
                response);
    }

}
