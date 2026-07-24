package com.carinsurance.genai.client;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ClaimsClientFallback implements ClaimsClient {

    @Override
    public List<ClaimDto> findByPolicyHolder(Long policyHolderId) {
        return List.of();
    }
}
