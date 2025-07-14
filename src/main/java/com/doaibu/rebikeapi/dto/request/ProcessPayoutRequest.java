package com.doaibu.rebikeapi.dto.request;

import com.doaibu.rebikeapi.constant.PayoutStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProcessPayoutRequest {
    private PayoutStatus status;
    private String notes;
}