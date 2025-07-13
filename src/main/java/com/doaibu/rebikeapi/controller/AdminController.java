package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.*;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.service.*;
import com.doaibu.rebikeapi.util.ResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.doaibu.rebikeapi.dto.response.UsagePolicyResponse;
import com.doaibu.rebikeapi.service.UsagePolicyService;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(Endpoint.ADMIN)
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final TransactionService transactionService;
    private final PickupPointService pickupPointService;
    private final PayoutService payoutService;
    private final AdminDashboardService adminDashboardService;
    private final FraudDetectionService fraudDetectionService;
    private final BusinessInsightService businessInsightService;
    private final AuthService authService;
    private final UsagePolicyService usagePolicyService;
    private final PlatformFinanceService platformFinanceService;

    @GetMapping("/usage-policies")
    public ResponseEntity<?> getAllUsagePolicies() {
        List<UsagePolicyResponse> response = usagePolicyService.getAllUsagePolicies();
        return ResponseUtil.response(
                HttpStatus.OK,
                "All usage policies retrieved successfully.",
                response);
    }

    @PostMapping("/usage-policies")
    public ResponseEntity<?> createUsagePolicy(@Valid @RequestBody UsagePolicyRequest request) {
        UsagePolicyResponse response = usagePolicyService.createUsagePolicy(request);
        return ResponseUtil.response(
                HttpStatus.CREATED,
                "Usage policy created successfully.",
                response);
    }

    @PutMapping("/usage-policies/{policyId}")
    public ResponseEntity<?> updateUsagePolicy(@PathVariable String policyId, @Valid @RequestBody UsagePolicyRequest request) {
        UsagePolicyResponse response = usagePolicyService.updateUsagePolicy(policyId, request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Usage policy updated successfully.",
                response);
    }

    @DeleteMapping("/usage-policies/{policyId}")
    public ResponseEntity<?> deleteUsagePolicy(@PathVariable String policyId) {
        usagePolicyService.deleteUsagePolicy(policyId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Usage policy deleted successfully.",
                null);
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestParam(required = false, defaultValue = "0") int page,
                                         @RequestParam(required = false, defaultValue = "10") int size,
                                         @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
                                         @RequestParam(required = false, defaultValue = "desc") String sortDirection) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection.equalsIgnoreCase("asc") ?
                Sort.Direction.ASC : Sort.Direction.DESC, sortBy));
        PagedResponse<UserResponse> response = userService.getAllUsers(pageable);
        return ResponseUtil.response(
                HttpStatus.OK,
                "All users retrieved successfully.",
                response);
    }

    @GetMapping("/users/{userProp}")
    public ResponseEntity<?> getUserById(@PathVariable String userProp) {
        UserResponse response = userService.getUserByProp(userProp);
        return ResponseUtil.response(
                HttpStatus.OK,
                "User details retrieved successfully.",
                response);
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable String userId, @RequestBody Map<String, Boolean> payload) {
        Boolean isEnabled = payload.get("isEnabled");
        if (isEnabled == null) {
            throw new CustomException.BadRequestException("Field 'isEnabled' with a boolean value is required.");
        }
        userService.updateUserStatus(userId, isEnabled);
        return ResponseUtil.response(
                HttpStatus.OK,
                "User status updated successfully.",
                null);
    }

    @GetMapping("/partners")
    public ResponseEntity<?> getAllPartners(@RequestParam(required = false, defaultValue = "0") int page,
                                            @RequestParam(required = false, defaultValue = "10") int size,
                                            @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
                                            @RequestParam(required = false, defaultValue = "asc") String sortDirection) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection.equalsIgnoreCase("asc") ?
                Sort.Direction.ASC : Sort.Direction.DESC, sortBy));

        PagedResponse<AdminPartnerResponse> response = userService.getAllPartners(pageable);
        return ResponseUtil.response(
                HttpStatus.OK,
                "All partners retrieved successfully.",
                response);
    }

    @GetMapping("/partners/{partnerProp}")
    public ResponseEntity<?> getPartnerById(@PathVariable String partnerProp) {
        AdminPartnerResponse response = userService.getPartnerByProp(partnerProp);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner details retrieved successfully.",
                response);
    }

    @PatchMapping("/users/{userId}/suspend")
    public ResponseEntity<?> suspendUser(@PathVariable String userId,
                                               @RequestBody SuspendUserRequest request) {
        userService.suspendUser(userId, request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "User suspended successfully.",
                null
        );
    }

    @PatchMapping("/partners/{partnerId}/verify")
    public ResponseEntity<?> verifyPartner(@PathVariable String partnerId, @RequestBody Map<String, Boolean> payload) {
        Boolean isVerified = payload.get("isVerified");
        if (isVerified == null) {
            throw new CustomException.BadRequestException("Field 'isVerified' with a boolean value is required.");
        }
        userService.verifyPartner(partnerId, isVerified);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner verification status updated successfully.",
                null);
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> getAllTransactions(Pageable pageable) {
        PagedResponse<TransactionDetailResponse> response = transactionService.getAllTransactions(pageable);
        return ResponseUtil.response(
                HttpStatus.OK,
                "All transactions retrieved successfully.",
                response);
    }

    @GetMapping("/transactions/{transactionId}")
    public ResponseEntity<?> getTransactionById(@PathVariable String transactionId) {
        TransactionDetailResponse response = transactionService.getTransactionDetails(transactionId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Transaction details retrieved successfully.",
                response);
    }

    @GetMapping("/transactions/partner/{partnerId}")
    public ResponseEntity<?> getTransactionByPartnerId(@RequestParam(required = false, defaultValue = "0") int page,
                                                       @RequestParam(required = false, defaultValue = "10") int size,
                                                       @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
                                                       @RequestParam(required = false, defaultValue = "asc") String sortDirection,
                                                       @PathVariable String partnerId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection.equalsIgnoreCase("asc") ?
                Sort.Direction.ASC : Sort.Direction.DESC, sortBy));

        PagedResponse<TransactionDetailResponse> response = transactionService.getTransactionDetailsByPartnerId(partnerId, pageable);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Transaction details retrieved successfully.",
                response);
    }

    @PostMapping("/transactions/{transactionId}/verify-payment")
    public ResponseEntity<?> verifyPayment(@PathVariable String transactionId,
                                           @RequestBody VerifyPaymentRequest request) {
        transactionService.verifyPayment(transactionId, request.isValid(), request.getReason());
        return ResponseUtil.response(
                HttpStatus.OK,
                "Payment verification processed.",
                null);
    }

    @PostMapping("/pickup-points")
    public ResponseEntity<?> createPickupPoint(@RequestBody PickupPointRequest request) {
        PickupPointResponse response = pickupPointService.createPickupPoint(request);
        return ResponseUtil.response(
                HttpStatus.CREATED,
                "Pickup point created successfully.",
                response);
    }

    @PutMapping("/pickup-points/{pointId}")
    public ResponseEntity<?> updatePickupPoint(@PathVariable String pointId, @RequestBody PickupPointRequest request) {
        PickupPointResponse response = pickupPointService.updatePickupPoint(pointId, request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Pickup point updated successfully.",
                response);
    }

    @DeleteMapping("/pickup-points/{pointId}")
    public ResponseEntity<?> deletePickupPoint(@PathVariable String pointId) {
        pickupPointService.deletePickupPoint(pointId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Pickup point deleted successfully.",
                null);
    }

    @GetMapping("/payouts")
    public ResponseEntity<?> getAllPayouts() {
        List<PayoutResponse> response = payoutService.getAllPayouts();
        return ResponseUtil.response(
                HttpStatus.OK,
                "All payout requests retrieved.",
                response);
    }

    @PostMapping("/payouts/{payoutId}/process")
    public ResponseEntity<?> processPayout(@PathVariable String payoutId, @RequestBody ProcessPayoutRequest request) {
        payoutService.processPayout(payoutId, request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Payout processed successfully.",
                null);
    }

    @GetMapping("/dashboard/summary")
    public ResponseEntity<?> getDashboardSummary() {
        DashboardSummaryResponse response = adminDashboardService.getDashboardSummary();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Dashboard summary retrieved successfully.",
                response);
    }

    @GetMapping("/fraud-alerts")
    public ResponseEntity<?> getFraudAlerts() {
        List<FlaggedTransactionResponse> response = fraudDetectionService.getFlaggedTransactions();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Fraud alerts retrieved successfully.",
                response);
    }

    @GetMapping("/recommendations")
    public ResponseEntity<?> getBusinessRecommendations() {
        List<BusinessRecommendationResponse> response = businessInsightService.generateRecommendations();
        return ResponseUtil.response(
                HttpStatus.OK,
                "Business recommendations retrieved successfully.",
                response);
    }

    @GetMapping("/platform-finance/balance")
    public ResponseEntity<?> getPlatformBalance() {
        PlatformBalanceResponse response = platformFinanceService.getPlatformBalance();
        return ResponseUtil.response(HttpStatus.OK, "Platform financial balance retrieved successfully", response);
    }

    @PostMapping("/platform-finance/withdraw")
    public ResponseEntity<?> withdrawPlatformEarnings(@RequestBody PlatformPayoutRequest request) {
        PlatformPayoutResponse response = platformFinanceService.performPlatformPayout(request);
        return ResponseUtil.response(HttpStatus.CREATED, "Platform payout recorded successfully", response);
    }

    @GetMapping("/platform-finance/history")
    public ResponseEntity<?> getPlatformPayoutHistory() {
        List<PlatformPayoutResponse> response = platformFinanceService.getPlatformPayoutHistory();
        return ResponseUtil.response(HttpStatus.OK, "Platform payout history retrieved successfully", response);
    }
}