//package com.doaibu.rebikeapi.service.impl;
//
//import com.doaibu.rebikeapi.config.MidtransConfig;
//import com.doaibu.rebikeapi.dto.request.PayoutRequestPayload;
//import com.doaibu.rebikeapi.entity.User;
//import com.doaibu.rebikeapi.exception.CustomException;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.HttpClientErrorException;
//import org.springframework.web.client.RestTemplate;
//
//import java.math.BigDecimal;
//import java.nio.charset.StandardCharsets;
//import java.util.Base64;
//import java.util.Collections;
//
//@Service
//@RequiredArgsConstructor
//public class MidtransIrisServiceImpl {
//
//    private final MidtransConfig midtransConfig;
//    private final RestTemplate restTemplate;
//
//    public void createPayout(User partner, BigDecimal amount, String referenceNo) {
//        String url = midtransConfig.getIrisApiUrl() + "/api/v1/payouts";
//
//        String apiKey = midtransConfig.getIrisApiKey();
//        String encodedAuth = Base64.getEncoder().encodeToString((apiKey + ":").getBytes(StandardCharsets.UTF_8));
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
//        headers.set("Authorization", "Basic " + encodedAuth);
//
//        PayoutRequestPayload.PayoutDetail payoutDetail = PayoutRequestPayload.PayoutDetail.builder()
//                .beneficiaryName(partner.getPartnerDetail().getBankAccountName())
//                .beneficiaryAccount(partner.getPartnerDetail().getBankAccountNumber())
//                .beneficiaryBank(partner.getPartnerDetail().getBankName().toLowerCase())
//                .beneficiaryEmail(partner.getEmail())
//                .amount(amount.toPlainString())
//                .referenceNo(referenceNo)
//                .notes("Rebike Payout " + referenceNo)
//                .build();
//
//        PayoutRequestPayload payload = PayoutRequestPayload.builder()
//                .payouts(Collections.singletonList(payoutDetail))
//                .build();
//
//        HttpEntity<PayoutRequestPayload> entity = new HttpEntity<>(payload, headers);
//
//        try {
//            restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
//        } catch (HttpClientErrorException e) {
//            throw new CustomException.PaymentException("Failed to create payout via Midtrans Iris: " + e.getResponseBodyAsString());
//        }
//    }
//}