package com.doaibu.rebikeapi.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartnerUpdateRequest {
    private String bankName;
    private String bankAccountName;
    private String bankAccountNumber;
}
