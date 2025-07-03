package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.dto.request.CreatePaymentRequest;
import com.doaibu.rebikeapi.dto.response.MidtransChargeResponse;
import com.doaibu.rebikeapi.entity.Payment;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.PaymentRepository;
import com.doaibu.rebikeapi.config.MidtransConfig;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.service.MidtransService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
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
    private final TransactionRepository transactionRepository;

    public MidtransChargeResponse createTransaction(CreatePaymentRequest request) {
        /** For integration with FE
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

         payload.put("transaction_details", transactionDetails);
         payload.put("customer_details", customerDetails);

         HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
         ResponseEntity<MidtransChargeResponse> response = restTemplate.exchange(
         config.getApiUrl(),
         HttpMethod.POST,
         entity,
         MidtransChargeResponse.class
         );

         return response.getBody();*/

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
        String paymentType = (String) payload.get("payment_type");
        String trxStatus = (String) payload.get("transaction_status");
        BigDecimal amount = new BigDecimal((String) payload.get("gross_amount"));

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Payment not found."));

        PaymentStatus status = null;
        if ("settlement".equals(trxStatus)) {
            status = PaymentStatus.PAID;
        } else if ("expired".equals(trxStatus)) {
            status = PaymentStatus.EXPIRED;
        } else if ("cancelled".equals(trxStatus)) {
            status = PaymentStatus.CANCELLED;
        }

        payment.setOrderId(orderId);
        payment.setPaymentType(paymentType);
        payment.setStatus(status);
        payment.setAmount(amount);
        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        Transaction transaction = payment.getTransaction();
        transaction.setPaymentStatus(status);
        transactionRepository.save(transaction);
    }
}