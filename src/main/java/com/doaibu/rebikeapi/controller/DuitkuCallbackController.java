package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.config.MidtransConfig;
import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.constant.PayoutStatus;
import com.doaibu.rebikeapi.dto.request.DuitkuDisbursementCallback;
import com.doaibu.rebikeapi.entity.Payout;
import com.doaibu.rebikeapi.repository.PayoutRepository;
import com.doaibu.rebikeapi.util.DuitkuSignatureUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping(Endpoint.API + "/callback/duitku")
@RequiredArgsConstructor
public class DuitkuCallbackController {

    private final PayoutRepository payoutRepository;
    private final MidtransConfig paymentGatewayConfig;

    @PostMapping("/disbursement")
    public ResponseEntity<Map<String, String>> handleDisbursementCallback(@RequestBody DuitkuDisbursementCallback callback) {
        String merchantCode = paymentGatewayConfig.getDuitkuMerchantCode();
        String apiKey = paymentGatewayConfig.getDuitkuApiKey();

        String expectedSignature = DuitkuSignatureUtil.generateDisbursementCallbackSignature(
                merchantCode,
                callback.getAmount(),
                callback.getReferenceNo(),
                apiKey
        );

        if (!expectedSignature.equals(callback.getSignature())) {
            return ResponseEntity.badRequest().body(Map.of("status", "01", "message", "Invalid Signature"));
        }

        String payoutId = callback.getReferenceNo().replace("PAYOUT-", "");
        Optional<Payout> payoutOptional = payoutRepository.findById(payoutId);

        if (payoutOptional.isPresent()) {
            Payout payout = payoutOptional.get();
            if ("SUCCESS".equalsIgnoreCase(callback.getStatus())) {
                payout.setStatus(PayoutStatus.APPROVED);
            } else {
                payout.setStatus(PayoutStatus.REJECTED);
                payout.setNotes("Duitku disbursement failed with status: " + callback.getStatus());
            }
            payoutRepository.save(payout);
        }

        return ResponseEntity.ok(Map.of("status", "00", "message", "SUCCESS"));
    }
}