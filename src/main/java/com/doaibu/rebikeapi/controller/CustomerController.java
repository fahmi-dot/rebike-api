package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.TransactionRequest;
import com.doaibu.rebikeapi.dto.response.MidtransChargeResponse;
import com.doaibu.rebikeapi.dto.response.TransactionDetailResponse;
import com.doaibu.rebikeapi.dto.response.TransactionResponse;
import com.doaibu.rebikeapi.dto.response.UserResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.service.TransactionService;
import com.doaibu.rebikeapi.service.UserService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping(Endpoint.CUSTOMER)
@RequiredArgsConstructor
public class CustomerController {

    private final TransactionService transactionService;
    private final UserService userService;

    @PostMapping("/transactions")
    public ResponseEntity<?> createBooking(@RequestBody TransactionRequest request) {
        MidtransChargeResponse response = transactionService.createBooking(request);
        return ResponseUtil.response(
                HttpStatus.CREATED,
                "Booking created successfully",
                response);
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> getTransactionHistory(Pageable pageable) {
        PagedResponse<TransactionResponse> response = transactionService.getTransactionHistory(pageable);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Transaction history retrieved successfully",
                response);
    }

    @GetMapping("/transactions/{transactionId}")
    public ResponseEntity<?> getTransactionDetails(@PathVariable String transactionId) {
        TransactionDetailResponse response = transactionService.getTransactionDetails(transactionId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Transaction details retrieved successfully",
                response);
    }

//    @PostMapping("/transactions/{transactionId}/payment")
//    public ResponseEntity<?> uploadPaymentProof(@PathVariable String transactionId,
//                                                @RequestParam("paymentProof") MultipartFile paymentProof) {
//        String paymentProofUrl = "http://example.com/payment_proofs/" + transactionId + "_"
//                + paymentProof.getOriginalFilename();
//        transactionService.uploadPaymentProof(transactionId, paymentProofUrl);
//        return ResponseUtil.response(
//                HttpStatus.OK,
//                "Payment proof uploaded successfully",
//                null);
//    }

    // New endpoint for getting customer's own profile
    @GetMapping("/profile")
    public ResponseEntity<?> getMyCustomerProfile() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId;
        if (principal instanceof User) {
            userId = ((User) principal).getId();
        } else {
            throw new CustomException.AuthenticationException("User not authenticated or principal type is not User.");
        }

        UserResponse response = userService.getCustomerProfile(userId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Customer profile retrieved successfully",
                response);
    }
}
