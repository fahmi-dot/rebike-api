package com.doaibu.rebikeapi.entity;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "mst_partner")
public class Partner {
    @Id
    private String id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    @Column(name = "location_name", nullable = true)
    private String locationName;

    @Column(name = "bank_name", nullable = true)
    private String bankName;

    @Column(name = "bank_account_name", nullable = true)
    private String bankAccountName;

    @Column(name = "bank_account_number", nullable = true)
    private String bankAccountNumber;

    @Column(name = "is_verified", nullable = false)
    private boolean isVerified;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Column(name = "location", columnDefinition = "geography(Point, 4326)")
    private Point location;
}

