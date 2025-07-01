package com.doaibu.rebikeapi.dto.request;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CreatePaymentRequest {
    private String orderId;
    private BigDecimal grossAmount;
    private String customerName;
    private String customerEmail;
    private String bank;
}

