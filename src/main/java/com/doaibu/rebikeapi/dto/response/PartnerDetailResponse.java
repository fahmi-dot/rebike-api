package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.entity.User;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PartnerDetailResponse {
    private String bankName;
    private String bankAccountName;
    private String bankAccountNumber;
    private boolean isVerified;

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String photoUrl;
}
