package com.doaibu.rebikeapi.dto.request;

import com.doaibu.rebikeapi.constant.PayoutStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessPayoutRequest {
    private PayoutStatus status;
    private String notes;
}