package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.PayoutRequest;
import com.doaibu.rebikeapi.dto.request.ProcessPayoutRequest;
import com.doaibu.rebikeapi.dto.response.PayoutResponse;

import java.util.List;

public interface PayoutService {
    PayoutResponse requestPayout(PayoutRequest request);
    void processPayout(String payoutId, ProcessPayoutRequest request);
    List<PayoutResponse> getPayoutsForPartner();
    List<PayoutResponse> getAllPayouts();
}