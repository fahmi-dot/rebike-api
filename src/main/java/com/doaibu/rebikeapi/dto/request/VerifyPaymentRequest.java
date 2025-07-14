package com.doaibu.rebikeapi.dto.request;

import lombok.Data;

@Data
public class VerifyPaymentRequest {
    private boolean isValid;
    private String reason;
}