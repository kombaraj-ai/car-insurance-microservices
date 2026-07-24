package com.carinsurance.genai.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "policies-service", fallback = PoliciesClientFallback.class)
public interface PoliciesClient {

    @GetMapping("/policies/policyholder/{policyHolderId}")
    List<PolicyDto> findByPolicyHolder(@PathVariable("policyHolderId") Long policyHolderId);
}
