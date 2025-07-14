package com.doaibu.rebikeapi.dto.request;

import com.doaibu.rebikeapi.constant.PayoutStatus;
import lombok.Data;

@Data
public class ProcessPayoutRequest {
    private PayoutStatus status;
    private String notes;
}