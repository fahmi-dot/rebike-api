package com.doaibu.rebikeapi.dto.request;

import lombok.Getter;

@Getter
public class PartnerUpdateRequest {
    private String bankName;
    private String bankAccountName;
    private String bankAccountNumber;
}
