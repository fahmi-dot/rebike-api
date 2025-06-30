package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.VerifyPartnerRequest;
import com.doaibu.rebikeapi.dto.request.VerifyPaymentRequest;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.TransactionDetailResponse;
import com.doaibu.rebikeapi.service.UserService;
import com.doaibu.rebikeapi.service.TransactionService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Endpoint.ADMIN)
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final TransactionService transactionService;

    @PostMapping("/partners/{partnerId}/verify")
    public ResponseEntity<?> verifyPartner(@PathVariable String partnerId,
            @RequestBody VerifyPartnerRequest request) {
        userService.verifyPartner(partnerId, request.isVerified());

        return ResponseUtil.response(
                HttpStatus.OK,
                "Partner verified successfully",
                null);
    }

    @PostMapping("/transactions/{transactionId}/verify-payment")
    public ResponseEntity<?> verifyPayment(@PathVariable String transactionId,
            @RequestBody VerifyPaymentRequest request) {
        transactionService.verifyPayment(transactionId, request.isValid(), request.getReason());

        return ResponseUtil.response(
                HttpStatus.OK,
                "Payment verification processed",
                null);
    }

    @GetMapping("/partners")
    public ResponseEntity<?> getAllPartners() {
        List<AdminPartnerResponse> response = userService.getAllPartners();

        return ResponseUtil.response(
                HttpStatus.OK,
                "All partners retrieved successfully",
                response);
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> getAllTransactions() {
        List<TransactionDetailResponse> response = transactionService.getAllTransactions();

        return ResponseUtil.response(
                HttpStatus.OK,
                "All transactions retrieved successfully",
                response);
    }

}
