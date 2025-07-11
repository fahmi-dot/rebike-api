package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PartnerDetailResponse {
    private String bankName;
    private String bankAccountName;
    private String bankAccountNumber;
    private boolean isVerified;
    private String locationName;

    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String phoneNumber;
    private String photoUrl;

    private Double latitude;
    private Double longitude;
}