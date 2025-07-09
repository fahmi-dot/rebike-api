package com.doaibu.rebikeapi.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MidtransChargeResponse {
    @JsonProperty("transaction_id")
    private String transactionId;

    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("payment_type")
    private String paymentType;

    @JsonProperty("transaction_status")
    private String transactionStatus;

    @JsonProperty("va_numbers")
    private Object vaNumbers;

    @JsonProperty("token")
    private String token;

    @JsonProperty("redirect_url")
    private String redirectUrl;
}
