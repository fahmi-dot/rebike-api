package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.NegotiationStatus;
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
public class TransactionDetailResponse {
    private String transactionID;
    private LocalDateTime bookingDate;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal baseCost;
    private BigDecimal additionalCost;
    private BigDecimal totalCost;
    private PaymentStatus paymentStatus;
    private BookingStatus bookingStatus;
    private BikeResponse bike;
    private PartnerDetailResponse partner;
    private UserResponse customer;
    private PickupPointResponse pickupPoint;
    private BigDecimal offeredPrice;
    private NegotiationStatus negotiationStatus;
    private LocalDateTime currentServerTime;
}