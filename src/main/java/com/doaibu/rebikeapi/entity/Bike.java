package com.doaibu.rebikeapi.entity;

import com.doaibu.rebikeapi.constant.BikeStatus;
import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "mst_bike")
public class Bike {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(name = "photo_url", nullable = false)
    private String photoURL;

    @Column(nullable = false)
    private String brand;

    @Column(name = "plate_number", nullable = false, unique = true)
    private String plateNumber;

    @Column(nullable = false)
    private int year;

    @Column(name = "machine_capacity", nullable = false)
    private String machineCapacity;

    @Column(name = "transmission_type", nullable = false)
    private String transmissionType;

    @Column(name = "weekday_price_per_day", nullable = false)
    private BigDecimal weekdayPricePerDay;

    @Column(name = "weekend_price_per_day", nullable = false)
    private BigDecimal weekendPricePerDay;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BikeStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private User partner;

    @OneToMany(mappedBy = "bike", cascade = CascadeType.ALL)
    private Set<Transaction> transactions;

    @ManyToMany
    @JoinTable(
            name = "trx_bike_usage_policy",
            joinColumns = @JoinColumn(name = "bike_id"),
            inverseJoinColumns = @JoinColumn(name = "usage_policy_id")
    )
    private Set<UsagePolicy> usagePolicies;

    @Version
    private Long version;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Bike bike = (Bike) o;
        return id != null && Objects.equals(id, bike.id);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(id);
    }

}