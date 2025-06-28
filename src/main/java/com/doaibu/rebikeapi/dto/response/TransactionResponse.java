package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class TransactionResponse {
    private String transactionID;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal baseCost;
    private BigDecimal totalCost;
    private PaymentStatus paymentStatus;
    private BookingStatus bookingStatus;

    @Data
    @Builder
    public static class AdditionalFeeResponse {
        private String feeID;
        private String description;
        private BigDecimal amount;
    }
}
