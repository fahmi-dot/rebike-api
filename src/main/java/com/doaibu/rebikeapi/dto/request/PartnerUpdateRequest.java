package com.doaibu.rebikeapi.dto.request;

import lombok.Data;

@Data
public class PartnerUpdateRequest {
    private String bankName;
    private String bankAccountName;
    private String bankAccountNumber;
}
