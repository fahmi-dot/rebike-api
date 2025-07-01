package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.*;
import com.doaibu.rebikeapi.service.BikeService;
import com.doaibu.rebikeapi.service.PartnerService;
import com.doaibu.rebikeapi.service.PayoutService;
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
    private final PayoutService payoutService;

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
        BikeResponse bikeResponse = bikeService.updateBike(bikeId, bikeRequest);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Bike updated successfully",
                bikeResponse);
    }

    @DeleteMapping("/bikes/{bikeId}")
    public ResponseEntity<?> deleteBike(@PathVariable String bikeId) {
        bikeService.deleteBike(bikeId);

        return ResponseUtil.response(
                HttpStatus.OK,
                "Bike deleted successfully",
                null);
    }

    @PostMapping("/transactions/{transactionId}/confirm")
    public ResponseEntity<?> confirmTransaction(@PathVariable String transactionId,
            @RequestBody ConfirmTransactionRequest request) {
        transactionService.confirmTransaction(transactionId, request.getStatus());
        return ResponseUtil.response(
                HttpStatus.OK,
                "Transaction status updated successfully",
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

    @GetMapping("/financial-summary")
    public ResponseEntity<?> getFinancialSummary() {
        FinancialSummaryResponse response = transactionService.getFinancialSummaryForPartner();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Financial summary retrieved successfully",
                response);
    }

    @PutMapping("/bikes/{bikeId}/status")
    public ResponseEntity<?> updateBikeStatus(@PathVariable String bikeId,
            @RequestBody UpdateBikeStatusRequest request) {
        BikeResponse response = bikeService.updateBikeStatus(bikeId, request.getStatus());
        return ResponseUtil.response(
                HttpStatus.OK,
                "Bike status updated successfully",
                response);
    }

    @GetMapping("/payouts")
    public ResponseEntity<?> getPayoutHistory() {
        List<PayoutResponse> response = payoutService.getPayoutsForPartner();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Payout history retrieved",
                response);
    }

    @PostMapping("/payouts")
    public ResponseEntity<?> requestPayout(@RequestBody PayoutRequest request) {
        PayoutResponse response = payoutService.requestPayout(request);
        return ResponseUtil.response(
                HttpStatus.CREATED,
                "Payout request submitted",
                response);
    }

    @GetMapping("/dashboard/revenue-trend")
    public ResponseEntity<?> getRevenueTrend() {
        RevenueTrendResponse response = transactionService.getRevenueTrendForPartner();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Revenue trend retrieved successfully",
                response
        );
    }
}
