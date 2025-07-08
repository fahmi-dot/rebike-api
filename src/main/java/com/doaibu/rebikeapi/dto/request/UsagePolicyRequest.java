package com.doaibu.rebikeapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UsagePolicyRequest {
    @NotBlank(message = "Policy name cannot be blank")
    private String policyName;

    private String description;

    @NotNull(message = "isPermitted must be true or false")
    private Boolean isPermitted;
}