package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.*;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.service.*;
import com.doaibu.rebikeapi.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping(Endpoint.PARTNER)
@RequiredArgsConstructor
public class PartnerController {

    private final BikeService bikeService;
    private final PartnerService partnerService;
    private final TransactionService transactionService;
    private final PayoutService payoutService;
    private final UserService userService;

    private final UsagePolicyService usagePolicyService;
    private final PickupPointService pickupPointService;

    @PutMapping("/profile")
    public ResponseEntity<?> updatePartnerProfile(@RequestBody PartnerDetailUpdateRequest request) {
        partnerService.updatePartnerProfile(request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Profile updated successfully",
                null);
    }

    @PatchMapping("/active")
    public ResponseEntity<?> activeInactiveProfile() {
        partnerService.activeInactiveProfile();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Update status asctive profile successfully",
                null);
    }

    @PostMapping(value = "/bikes", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> addBike(
            @RequestParam("name") String name,
            @RequestParam("plateNumber") String plateNumber,
            @RequestParam("brand") String brand,
            @RequestParam("year") int year,
            @RequestParam("machineCapacity") String machineCapacity,
            @RequestParam("transmissionType") String transmissionType,
            @RequestParam("weekdayPricePerDay") BigDecimal weekdayPricePerDay,
            @RequestParam("weekendPricePerDay") BigDecimal weekendPricePerDay,
            @RequestPart("file") MultipartFile file) {
        BikeResponse response = bikeService.addBike(name, plateNumber, brand, year, machineCapacity, transmissionType, weekdayPricePerDay, weekendPricePerDay, file);
        return ResponseUtil.response(
                HttpStatus.CREATED,
                "Bike added successfully",
                response);
    }

    @GetMapping("/bikes")
    public ResponseEntity<?> getAllMyBikes(@RequestParam(required = false, defaultValue = "0") int page,
                                           @RequestParam(required = false, defaultValue = "10") int size,
                                           @RequestParam(required = false, defaultValue = "name") String sortBy,
                                           @RequestParam(required = false, defaultValue = "asc") String sortDirection) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection.equalsIgnoreCase("asc") ?
                Sort.Direction.ASC : Sort.Direction.DESC, sortBy));

        PagedResponse<BikeResponse> response = bikeService.getAllMyBikes(pageable);
        return ResponseUtil.response(
                HttpStatus.OK,
                "All my bikes retrieved successfully",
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
    public ResponseEntity<?> updateBike(@PathVariable String bikeId, @RequestBody BikeRequest request) {
        BikeResponse bikeResponse = bikeService.updateBike(bikeId, request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Bike updated successfully",
                bikeResponse);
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

    @DeleteMapping("/bikes/{bikeId}")
    public ResponseEntity<?> deleteBike(@PathVariable String bikeId) {
        bikeService.deleteBike(bikeId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Bike deleted successfully",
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

    @GetMapping("/transactions")
    public ResponseEntity<?> getTransactions(@RequestParam(required = false, defaultValue = "0") int page,
                                             @RequestParam(required = false, defaultValue = "10") int size,
                                             @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
                                             @RequestParam(required = false, defaultValue = "asc") String sortDirection,
                                             @RequestParam(required = false) BookingStatus status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection.equalsIgnoreCase("asc") ?
                Sort.Direction.ASC : Sort.Direction.DESC, sortBy));

        PagedResponse<TransactionDetailResponse> response = transactionService.getTransactionsForPartner(pageable, status);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner transactions retrieved successfully",
                response);
    }

    @GetMapping("/transactions/{transactionId}")
    public ResponseEntity<?> getTransactionDetails(@PathVariable String transactionId) {
        TransactionDetailResponse response = transactionService.getTransactionDetails(transactionId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner transaction details retrieved successfully",
                response);
    }

    @PatchMapping("transactions/{transactionId}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable String transactionId) {
        transactionService.processFailedOrCancelledPayment(transactionId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Booking cancelled successfully",
                null
        );
    }

    @PostMapping("/transactions/{transactionId}/status")
    public ResponseEntity<?> updateBookingStatus(@PathVariable String transactionId,
                                                 @RequestBody ConfirmTransactionRequest request) {
        transactionService.updateBookingStatusByPartner(transactionId, request.getStatus());
        return ResponseUtil.response(
                HttpStatus.OK,
                "Transaction status updated successfully",
                null);
    }

    @GetMapping("/financial-summary")
    public ResponseEntity<?> getFinancialSummary() {
        FinancialSummaryResponse response = transactionService.getFinancialSummaryForPartner();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Financial summary retrieved successfully",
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

    @GetMapping("/profile")
    public ResponseEntity<?> getMyPartnerProfile() {
        PartnerDetailResponse response = userService.getPartnerProfile();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner profile retrieved successfully",
                response);
    }

    @PostMapping("/usage-policies")
    public ResponseEntity<?> createUsagePolicy(@RequestBody UsagePolicyRequest request) {
        UsagePolicyResponse response = usagePolicyService.createPartnerPolicy(request);
        return ResponseUtil.response(
                HttpStatus.CREATED,
                "Custom usage policy created successfully",
                response);
    }

    @PostMapping("/pickup-points")
    public ResponseEntity<?> createPickupPoint(@RequestBody PickupPointRequest request) {
        PickupPointResponse response = pickupPointService.createPartnerPickupPoint(request);
        return ResponseUtil.response(
                HttpStatus.CREATED,
                "Pickup point created successfully",
                response);
    }

    @GetMapping("/usage-policies")
    public ResponseEntity<?> getMyUsagePolicies() {
        List<UsagePolicyResponse> response = usagePolicyService.getPoliciesForPartner();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner's custom usage policies retrieved successfully",
                response);
    }

    @DeleteMapping("/usage-policies/{usagePolicyId}")
    public ResponseEntity<?> deleteUsagePolicy(@PathVariable String usagePolicyId) {
        usagePolicyService.deleteUsagePolicy(usagePolicyId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Usage policy deleted successfully",
                null
        );
    }

    @GetMapping("/pickup-points")
    public ResponseEntity<?> getMyPickupPoints() {
        List<PickupPointResponse> response = pickupPointService.getPickupPointsForPartner();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner's pickup points retrieved successfully",
                response);
    }

    @GetMapping("/payouts/balance")
    public ResponseEntity<?> getWithdrawableBalance() {
        WithdrawableBalanceResponse response = payoutService.getWithdrawableBalance();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Withdrawable balance retrieved successfully",
                response);
    }
}
