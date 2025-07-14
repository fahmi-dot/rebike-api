package com.doaibu.rebikeapi.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayoutRequestPayload {
    private List<PayoutDetail> payouts;

    @Data
    @Builder
    public static class PayoutDetail {
        @JsonProperty("beneficiary_name")
        private String beneficiaryName;

        @JsonProperty("beneficiary_account")
        private String beneficiaryAccount;

        @JsonProperty("beneficiary_bank")
        private String beneficiaryBank;

        @JsonProperty("beneficiary_email")
        private String beneficiaryEmail;

        private String amount;

        private String notes;

        @JsonProperty("reference_no")
        private String referenceNo;
    }
}