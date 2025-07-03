package com.doaibu.rebikeapi.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DuitkuDisbursementCallback {
    private String merchantCode;
    private String amount;
    @JsonProperty("merchantOrderDetailId")
    private String referenceNo;
    private String status;
    private String signature;
}