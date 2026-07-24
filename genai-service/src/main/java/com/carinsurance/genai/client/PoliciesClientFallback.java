package com.carinsurance.genai.client;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PoliciesClientFallback implements PoliciesClient {

    @Override
    public List<PolicyDto> findByPolicyHolder(Long policyHolderId) {
        return List.of();
    }
}
