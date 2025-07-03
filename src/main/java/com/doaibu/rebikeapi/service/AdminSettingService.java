package com.doaibu.rebikeapi.service;

import java.math.BigDecimal;

public interface AdminSettingService {
    BigDecimal getPlatformFeePercentage();
    void updatePlatformFeePercentage(BigDecimal newFee);
}