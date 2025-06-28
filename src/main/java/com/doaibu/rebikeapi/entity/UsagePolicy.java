package com.doaibu.rebikeapi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "mst_usage_policy")
public class UsagePolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "policy_name", nullable = false)
    private String policyName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_permitted", nullable = false)
    private boolean isPermitted;

    @ManyToMany(mappedBy = "usagePolicies")
    private Set<Bike> bikes;
}
