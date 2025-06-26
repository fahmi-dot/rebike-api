package com.doaibu.rebikeapi.entity;

import com.doaibu.rebikeapi.constant.BikeStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "mst_bikes")
public class Bike {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "plate_number", nullable = false, unique = true)
    private String plateNumber;

    @Column(nullable = false)
    private int year;

    @Column(name = "machine_capacity", nullable = false)
    private String machineCapacity;

    @Column(nullable = false)
    private String brand;

    @Column(name = "transmission_type", nullable = false)
    private String transmissionType;

    @Column(name = "weekday_price", nullable = false)
    private BigDecimal weekdayPrice;

    @Column(name = "weekend_price", nullable = false)
    private BigDecimal weekendPrice;

    @Column(name = "can_go_to_bromo", nullable = false)
    private boolean canGoToBromo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BikeStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lessor_id", nullable = false)
    private User lessor;

    @OneToMany(mappedBy = "bike", cascade = CascadeType.ALL)
    private List<Transaction> transactions;
}