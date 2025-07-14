package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.dto.request.CreatePaymentRequest;
import com.doaibu.rebikeapi.dto.response.MidtransChargeResponse;
import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.Payment;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.BikeRepository;
import com.doaibu.rebikeapi.repository.PaymentRepository;
import com.doaibu.rebikeapi.config.MidtransConfig;
import com.doaibu.rebikeapi.service.MidtransService;
import com.doaibu.rebikeapi.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MidtransServiceImpl implements MidtransService {

    private final PaymentRepository paymentRepository;
    private final MidtransConfig config;
    private final RestTemplate restTemplate;

    private TransactionService transactionService;
    private BikeRepository bikeRepository;

    @Autowired
    public void setTransactionService(@Lazy TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public MidtransChargeResponse createTransaction(CreatePaymentRequest request) {
        String base64Key = Base64.getEncoder().encodeToString((config.getServerKey() + ":").getBytes());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + base64Key);

        Map<String, Object> payload = new HashMap<>();

        Map<String, Object> transactionDetails = Map.of(
                "order_id", request.getOrderId(),
                "gross_amount", request.getGrossAmount()
        );
        Map<String, Object> customerDetails = Map.of(
                "first_name", request.getCustomerName(),
                "email", request.getCustomerEmail()
        );

        payload.put("transaction_details", transactionDetails);
        payload.put("customer_details", customerDetails);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        ResponseEntity<MidtransChargeResponse> response = restTemplate.exchange(
                "https://app.sandbox.midtrans.com/snap/v1/transactions",
                HttpMethod.POST,
                entity,
                MidtransChargeResponse.class
        );

        return response.getBody();
    }

    @Override
    public void handleWebhook(Map<String, Object> payload) {
        String orderId = (String) payload.get("order_id");
        String trxStatus = (String) payload.get("transaction_status");

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Payment with order ID " + orderId + " not found."));

        String transactionId = payment.getTransaction().getId();
        Bike bike = payment.getTransaction().getBike();

        if ("settlement".equals(trxStatus)) {
            payment.setStatus(PaymentStatus.PAID);

            bike.setStatus(BikeStatus.RENTED);
            bikeRepository.save(bike);

            transactionService.processSuccessfulPayment(transactionId);
        } else if ("expire".equals(trxStatus)) {
            payment.setStatus(PaymentStatus.EXPIRED);

            bike.setStatus(BikeStatus.AVAILABLE);
            bikeRepository.save(bike);

            transactionService.processFailedOrCancelledPayment(transactionId);
        } else if ("cancel".equals(trxStatus)) {
            payment.setStatus(PaymentStatus.CANCELLED);

            bike.setStatus(BikeStatus.AVAILABLE);
            bikeRepository.save(bike);

            transactionService.processFailedOrCancelledPayment(transactionId);
        }

        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);
    }

    @Autowired
    public void setBikeRepository(BikeRepository bikeRepository) {
        this.bikeRepository = bikeRepository;
    }
}