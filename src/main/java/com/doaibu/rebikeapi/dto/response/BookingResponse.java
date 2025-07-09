package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.PaymentStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BookingResponse {
    private String transactionId;
    private String orderId;
    private PaymentStatus paymentStatus;
    private String redirectUrl;
    private String token;
}
