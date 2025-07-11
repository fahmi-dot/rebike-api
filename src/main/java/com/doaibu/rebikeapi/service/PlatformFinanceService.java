package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.PlatformPayoutRequest;
import com.doaibu.rebikeapi.dto.response.PlatformBalanceResponse;
import com.doaibu.rebikeapi.dto.response.PlatformPayoutResponse;
import java.util.List;

public interface PlatformFinanceService {
    PlatformBalanceResponse getPlatformBalance();
    PlatformPayoutResponse performPlatformPayout(PlatformPayoutRequest request);
    List<PlatformPayoutResponse> getPlatformPayoutHistory();
}