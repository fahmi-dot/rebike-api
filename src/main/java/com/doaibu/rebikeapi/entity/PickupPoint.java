package com.doaibu.rebikeapi.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "mst_pickup_point")
public class PickupPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "location_name", nullable = false)
    private String locationName;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String address;
}
