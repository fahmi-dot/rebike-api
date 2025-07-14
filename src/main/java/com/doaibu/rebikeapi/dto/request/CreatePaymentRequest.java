package com.doaibu.rebikeapi.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreatePaymentRequest {
    private String orderId;
    private BigDecimal grossAmount;
    private String customerName;
    private String customerEmail;
    private String bank;
}

