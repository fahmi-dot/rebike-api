package com.doaibu.rebikeapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PartnerDetailResponse {
    private String partnerId;
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String phoneNumber;
    private String photoUrl;
    private boolean isActive;
    private boolean isNonLocked;
    private String suspensionReason;
    private LocationResponse location;
    private String bankName;
    private String bankAccountName;
    private String bankAccountNumber;
    private boolean isVerified;

    @Data
    @Builder
    public static class LocationResponse {
        private String locationName;
        private double latitude;
        private double longitude;
    }
}