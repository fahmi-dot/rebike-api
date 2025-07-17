package com.doaibu.rebikeapi.entity;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.NegotiationStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "trx_transaction")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "bike_id", nullable = false)
    private Bike bike;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(name = "pickup_location_point", columnDefinition = "geography(Point, 4326)", nullable = false)
    private Point pickupLocationPoint;

    @Column(name = "pickup_location_address", columnDefinition = "TEXT", nullable = false)
    private String pickupLocationAddress;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(name = "base_cost", nullable = false)
    private BigDecimal baseCost;

    @Column(name = "additional_costs", nullable = false)
    private BigDecimal additionalCosts;

    @Column(name = "total_cost", nullable = false)
    private BigDecimal totalCost;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_status", nullable = false)
    private BookingStatus bookingStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;

    @OneToOne(mappedBy = "transaction", cascade = CascadeType.ALL)
    private Payment payment;

    @Column(name = "booking_date")
    private LocalDateTime bookingDate;

    @Column(name = "is_flagged_as_potential_fraud")
    private boolean isFlaggedAsPotentialFraud = false;

    @Column(name = "fraud_flag_reason")
    private String fraudFlagReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "negotiation_status")
    private NegotiationStatus negotiationStatus;

    @Column(name = "offered_price")
    private BigDecimal offeredPrice;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}
