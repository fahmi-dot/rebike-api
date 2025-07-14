package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private String transactionID;
    private LocalDateTime bookingDate;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal baseCost;
    private BigDecimal additionalCost;
    private BigDecimal totalCost;
    private PaymentStatus paymentStatus;
    private BookingStatus bookingStatus;
    private String redirectUrl;
    private String bikePictureURL;
}
