package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.dto.request.UsagePolicyRequest;
import com.doaibu.rebikeapi.dto.response.UsagePolicyResponse;
import com.doaibu.rebikeapi.entity.UsagePolicy;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.UsagePolicyRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.UsagePolicyService;
import com.doaibu.rebikeapi.util.TokenHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsagePolicyServiceImpl implements UsagePolicyService {

    private final UsagePolicyRepository usagePolicyRepository;
    private final UserRepository userRepository;
    private final TokenHolder tokenHolder;

    @Override
    public List<UsagePolicyResponse> getAllUsagePolicies() {
        return usagePolicyRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UsagePolicyResponse createUsagePolicy(UsagePolicyRequest request) {
        UsagePolicy usagePolicy = UsagePolicy.builder()
                .policyName(request.getPolicyName())
                .description(request.getDescription())
                .isPermitted(request.getIsPermitted())
                .build();
        UsagePolicy savedPolicy = usagePolicyRepository.save(usagePolicy);
        return mapToResponse(savedPolicy);
    }

    @Override
    public UsagePolicyResponse updateUsagePolicy(String policyId, UsagePolicyRequest request) {
        UsagePolicy usagePolicy = usagePolicyRepository.findById(policyId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Usage policy not found with id: " + policyId));
        usagePolicy.setPolicyName(request.getPolicyName());
        usagePolicy.setDescription(request.getDescription());
        usagePolicy.setPermitted(request.getIsPermitted());

        UsagePolicy updatedPolicy = usagePolicyRepository.save(usagePolicy);
        return mapToResponse(updatedPolicy);
    }

    @Override
    @Transactional
    public void deleteUsagePolicy(String policyId) {
        UsagePolicy policy = usagePolicyRepository.findById(policyId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Usage policy not found with id: " + policyId));
        long bikeCount = usagePolicyRepository.countBikesByPolicy(policy);
        if (bikeCount > 0) {
            throw new CustomException.BadRequestException(
                    "Policy cannot be deleted. It is currently associated with " + bikeCount + " bike(s)."
            );
        }
        usagePolicyRepository.deleteById(policyId);
    }

    @Override
    public UsagePolicyResponse createPartnerPolicy(UsagePolicyRequest request) {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        UsagePolicy usagePolicy = UsagePolicy.builder()
                .policyName(request.getPolicyName())
                .description(request.getDescription())
                .isPermitted(request.getIsPermitted())
                .partner(partner)
                .build();
        UsagePolicy savedPolicy = usagePolicyRepository.save(usagePolicy);
        return mapToResponse(savedPolicy);
    }

    @Override
    public List<UsagePolicyResponse> getPoliciesForPartner() {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        return usagePolicyRepository.findByPartner(partner).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private UsagePolicyResponse mapToResponse(UsagePolicy policy) {
        return UsagePolicyResponse.builder()
                .id(policy.getId())
                .policyName(policy.getPolicyName())
                .description(policy.getDescription())
                .isPermitted(policy.isPermitted())
                .build();
    }
}