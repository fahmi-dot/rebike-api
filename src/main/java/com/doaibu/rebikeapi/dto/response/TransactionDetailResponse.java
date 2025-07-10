package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDetailResponse {
    private String transactionID;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal baseCost;
    private BigDecimal totalCost;
    private PaymentStatus paymentStatus;
    private BookingStatus bookingStatus;
    private BikeResponse bike;
    private UserResponse customer;
    private PickupPointResponse pickupPoint;
    private LocalDateTime currentServerTime;
}
