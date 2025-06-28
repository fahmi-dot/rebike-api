package com.doaibu.rebikeapi.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyPaymentRequest {
    private boolean isValid;
    private String reason;
}