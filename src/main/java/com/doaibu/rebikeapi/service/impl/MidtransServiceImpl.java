package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.entity.Payment;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.repository.PaymentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.doaibu.rebikeapi.config.MidtransConfig;
import com.doaibu.rebikeapi.dto.request.CreatePaymentRequest;
import com.doaibu.rebikeapi.dto.response.MidtransChargeResponse;
import com.doaibu.rebikeapi.service.MidtransService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class MidtransServiceImpl implements MidtransService {

    private final PaymentRepository paymentRepository;

    private final MidtransConfig config;
    private final RestTemplate restTemplate;

    public MidtransChargeResponse createTransaction(CreatePaymentRequest request) {
        String base64Key = Base64.getEncoder().encodeToString((config.getServerKey() + ":").getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Basic " + base64Key);

        Map<String, Object> payload = new HashMap<>();
        payload.put("payment_type", "bank_transfer");

        Map<String, Object> transactionDetails = Map.of(
                "order_id", request.getOrderId(),
                "gross_amount", request.getGrossAmount()
        );

        Map<String, Object> customerDetails = Map.of(
                "name", request.getCustomerName(),
                "email", request.getCustomerEmail()
        );

        Map<String, Object> bankTransfer = Map.of("bank", request.getBank());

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

        System.out.println(response.getBody());
        return response.getBody();
    }

    @Override
    public void handleWebhook(Map<String, Object> payload) {
        String orderId = (String) payload.get("order_id");
        String status = (String) payload.get("transaction_status");
        String transactionId = (String) payload.get("transaction_id");
        String paymentType = (String) payload.get("payment_type");
        BigDecimal grossAmount = new BigDecimal((String) payload.get("gross_amount"));

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(status);
        payment.setOrderId(transactionId);
        payment.setPaymentType(paymentType);
        payment.setAmount(grossAmount);
        payment.setUpdatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        Transaction transaction = payment.getTransaction();

        if ("settlement".equals(status)) {
            transaction.setPaymentStatus(PaymentStatus.PAID);
        } else if ("expire".equals(status)) {
            transaction.setPaymentStatus(PaymentStatus.EXPIRED);
        }
    }
}
