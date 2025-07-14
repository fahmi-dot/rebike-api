package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {
    private String transactionId;
    private String orderId;
    private PaymentStatus paymentStatus;
    private String redirectUrl;
    private String token;
}
