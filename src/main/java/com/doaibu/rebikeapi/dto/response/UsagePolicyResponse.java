package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UsagePolicyResponse {
    private String id;
    private String policyName;
    private String description;
    private boolean isPermitted;
}