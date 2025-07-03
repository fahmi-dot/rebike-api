package com.doaibu.rebikeapi.util;

import org.springframework.stereotype.Component;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Component
public class DuitkuSignatureUtil {

    public static String generateDisbursementSignature(String merchantCode, String merchantOrderId, String amount, String apiKey) {
        String data = merchantCode + merchantOrderId + amount + apiKey;
        return calculateMd5(data);
    }

    public static String generateDisbursementCallbackSignature(String merchantCode, String amount, String merchantOrderId, String apiKey) {
        String data = merchantCode + amount + merchantOrderId + apiKey;
        return calculateMd5(data);
    }

    private static String calculateMd5(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(data.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }
}