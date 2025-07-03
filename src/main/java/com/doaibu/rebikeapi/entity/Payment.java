package com.doaibu.rebikeapi.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.doaibu.rebikeapi.constant.PaymentStatus;

import jakarta.persistence.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "trx_payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true)
    private String orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(name = "payment_type")
    private String paymentType;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(name = "va_number")
    private String vaNumber;

    @Column(name = "bank")
    private String bank;

    @Column(name = "snap_url")
    private String snapUrl;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToOne
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
