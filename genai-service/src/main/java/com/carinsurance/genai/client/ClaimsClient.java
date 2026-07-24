package com.carinsurance.genai.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "claims-service", fallback = ClaimsClientFallback.class)
public interface ClaimsClient {

    @GetMapping("/claims/policyholder/{policyHolderId}")
    List<ClaimDto> findByPolicyHolder(@PathVariable("policyHolderId") Long policyHolderId);
}
