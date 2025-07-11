package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.PayoutRequest;
import com.doaibu.rebikeapi.dto.request.ProcessPayoutRequest;
import com.doaibu.rebikeapi.dto.response.PayoutResponse;
import com.doaibu.rebikeapi.dto.response.WithdrawableBalanceResponse;

import java.util.List;

public interface PayoutService {
    List<PayoutResponse> getAllPayouts();

    List<PayoutResponse> getPayoutsForPartner();

    PayoutResponse requestPayout(PayoutRequest request);

    void processPayout(String payoutId, ProcessPayoutRequest request);

    WithdrawableBalanceResponse getWithdrawableBalance();
}