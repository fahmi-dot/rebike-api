package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.dto.request.CreatePaymentRequest;
import com.doaibu.rebikeapi.dto.response.MidtransChargeResponse;
import com.doaibu.rebikeapi.entity.Payment;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.PaymentRepository;
import com.doaibu.rebikeapi.config.MidtransConfig;
import com.doaibu.rebikeapi.service.MidtransService;
import com.doaibu.rebikeapi.service.TransactionService;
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
public class MidtransServiceImpl implements MidtransService {

    private final PaymentRepository paymentRepository;
    private final MidtransConfig config;
    private final RestTemplate restTemplate;

    private TransactionService transactionService;

    public MidtransServiceImpl(PaymentRepository paymentRepository, MidtransConfig config, RestTemplate restTemplate) {
        this.paymentRepository = paymentRepository;
        this.config = config;
        this.restTemplate = restTemplate;
    }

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
                "name", request.getCustomerName(),
                "email", request.getCustomerEmail()
        );

        Map<String, Object> bankTransfer = Map.of("bank", request.getBank());

        payload.put("payment_type", "bank_transfer");
        payload.put("transaction_details", transactionDetails);
        payload.put("customer_details", customerDetails);
        payload.put("bank_transfer", bankTransfer);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
        ResponseEntity<MidtransChargeResponse> response = restTemplate.exchange(
                config.getApiUrl(),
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

        if ("settlement".equals(trxStatus)) {
            payment.setStatus(PaymentStatus.PAID);
            transactionService.processSuccessfulPayment(transactionId);
        } else if ("expire".equals(trxStatus)) {
            payment.setStatus(PaymentStatus.EXPIRED);
            transactionService.processFailedOrCancelledPayment(transactionId);
        } else if ("cancel".equals(trxStatus)) {
            payment.setStatus(PaymentStatus.CANCELLED);
            transactionService.processFailedOrCancelledPayment(transactionId);
        }

        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);
    }
}