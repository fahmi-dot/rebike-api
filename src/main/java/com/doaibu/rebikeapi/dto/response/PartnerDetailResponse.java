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
}
