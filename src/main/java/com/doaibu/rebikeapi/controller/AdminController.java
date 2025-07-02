package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.PickupPointRequest;
import com.doaibu.rebikeapi.dto.request.ProcessPayoutRequest;
import com.doaibu.rebikeapi.dto.request.VerifyPartnerRequest;
import com.doaibu.rebikeapi.dto.request.VerifyPaymentRequest;
import com.doaibu.rebikeapi.dto.response.*;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.service.*;
import com.doaibu.rebikeapi.util.ResponseUtil;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(Endpoint.ADMIN)
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final TransactionService transactionService;
    private final PickupPointService pickupPointService;
    private final PayoutService payoutService;
    private final AdminDashboardService adminDashboardService;

    @GetMapping("/partners")
    public ResponseEntity<?> getAllPartners(@RequestParam(required = false, defaultValue = "0") int page,
                                            @RequestParam(required = false, defaultValue = "10") int size,
                                            @RequestParam(required = false, defaultValue = "firstName") String sortBy,
                                            @RequestParam(required = false, defaultValue = "asc") String sortDirection) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection.equalsIgnoreCase("asc") ?
                Sort.Direction.ASC : Sort.Direction.DESC, sortBy));

        PagedResponse<AdminPartnerResponse> response = userService.getAllPartners(pageable);
        return ResponseUtil.response(
                HttpStatus.OK,
                "All partners retrieved successfully.",
                response);
    }

    @GetMapping("/partners/{partnerId}")
    public ResponseEntity<?> getPartnerById(@PathVariable String partnerId) {
        AdminPartnerResponse response = userService.getPartnerById(partnerId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner details retrieved successfully.",
                response);
    }

    @PostMapping("/partners/{partnerId}/verify")
    public ResponseEntity<?> verifyPartner(@PathVariable String partnerId,
                                           @RequestBody VerifyPartnerRequest request) {
        userService.verifyPartner(partnerId, request.isVerified());

        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner verified successfully.",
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

}
