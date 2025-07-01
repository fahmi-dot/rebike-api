package com.doaibu.rebikeapi.service;

import java.util.Map;

import com.doaibu.rebikeapi.dto.request.CreatePaymentRequest;
import com.doaibu.rebikeapi.dto.response.MidtransChargeResponse;

public interface MidtransService {
    MidtransChargeResponse createTransaction(CreatePaymentRequest request);

    void handleNotification(Map<String, Object> payload);
}
