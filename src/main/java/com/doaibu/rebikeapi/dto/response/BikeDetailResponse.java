package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.BikeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BikeDetailResponse {
    private String bikeID;
    private String name;
    private String photoURL;
    private String brand;
    private String plateNumber;
    private int year;
    private String transmissionType;
    private String machineCapacity;
    private BigDecimal weekdayPricePerDay;
    private BigDecimal weekendPricePerDay;
    private BikeStatus status;
    private Set<UsagePolicyResponse> usagePolicies;
    private PartnerInfo partner;

    @Data
    @Builder
    public static class UsagePolicyResponse {
        private String policyID;
        private String policyName;
        private String description;
        private boolean isPermitted;
    }

    @Data
    @Builder
    public static class PartnerInfo {
        private String partnerId;
        private String firstName;
        private String lastName;
        private Double latitude;
        private Double longitude;
        private boolean isVerified;
    }
}
