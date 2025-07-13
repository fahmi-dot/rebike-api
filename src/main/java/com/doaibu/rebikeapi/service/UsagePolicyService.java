package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.UsagePolicyRequest;
import com.doaibu.rebikeapi.dto.response.UsagePolicyResponse;

import java.util.List;

public interface UsagePolicyService {
    List<UsagePolicyResponse> getAllUsagePolicies();

    UsagePolicyResponse createUsagePolicy(UsagePolicyRequest request);

    UsagePolicyResponse updateUsagePolicy(String policyId, UsagePolicyRequest request);

    void deleteUsagePolicy(String policyId);

    UsagePolicyResponse createPartnerPolicy(UsagePolicyRequest request);

    List<UsagePolicyResponse> getPoliciesForPartner();
}