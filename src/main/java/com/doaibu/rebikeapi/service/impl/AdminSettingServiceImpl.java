package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.entity.SystemConfiguration;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.SystemConfigurationRepository;
import com.doaibu.rebikeapi.service.AdminSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AdminSettingServiceImpl implements AdminSettingService {

    private final SystemConfigurationRepository systemConfigRepository;
    private static final String FEE_KEY = "platform_fee_percentage";

    @Override
    public BigDecimal getPlatformFeePercentage() {
        return new BigDecimal(systemConfigRepository.findById(FEE_KEY)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Platform fee setting not found."))
                .getConfigValue());
    }

    @Override
    public void updatePlatformFeePercentage(BigDecimal newFee) {
        if (newFee.compareTo(BigDecimal.ZERO) < 0 || newFee.compareTo(new BigDecimal("100")) > 0) {
            throw new CustomException.BadRequestException("Fee percentage must be between 0 and 100.");
        }
        BigDecimal feeValue = newFee.divide(new BigDecimal("100"));

        SystemConfiguration feeConfig = systemConfigRepository.findById(FEE_KEY)
                .orElse(SystemConfiguration.builder().configKey(FEE_KEY).build());

        feeConfig.setConfigValue(feeValue.toPlainString());
        systemConfigRepository.save(feeConfig);
    }
}