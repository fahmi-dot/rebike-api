package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.config.MidtransConfig;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.util.DuitkuSignatureUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class DuitkuServiceImpl {

    private final MidtransConfig paymentGatewayConfig;
    private final RestTemplate restTemplate;

    public void createPayout(User partner, BigDecimal amount, String referenceNo) {
        String url = paymentGatewayConfig.getDuitkuDisbursementUrl();
        String merchantCode = paymentGatewayConfig.getDuitkuMerchantCode();
        String apiKey = paymentGatewayConfig.getDuitkuApiKey();
        String amountString = amount.toPlainString();

        String signature = DuitkuSignatureUtil.generateDisbursementSignature(merchantCode, referenceNo, amountString, apiKey);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("merchantCode", merchantCode);
        map.add("accountNumber", partner.getPartnerDetail().getBankAccountNumber());
        map.add("bankCode", partner.getPartnerDetail().getBankName());
        map.add("amount", amountString);
        map.add("merchantOrderDetailId", referenceNo);
        map.add("beneficiaryName", partner.getPartnerDetail().getBankAccountName());
        map.add("beneficiaryEmail", partner.getEmail());
        map.add("remark", "Rebike Payout " + referenceNo);
        map.add("signature", signature);

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(map, headers);

        try {
            restTemplate.postForEntity(url, entity, String.class);
        } catch (HttpClientErrorException e) {
            throw new CustomException.PaymentException("Failed to create payout via Duitku: " + e.getResponseBodyAsString());
        }
    }
}