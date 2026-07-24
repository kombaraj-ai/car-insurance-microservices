package com.carinsurance.policies.web;

import com.carinsurance.policies.model.Policy;
import com.carinsurance.policies.repository.PolicyRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/policies")
public class PolicyController {

    private final PolicyRepository policyRepository;

    public PolicyController(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @GetMapping("/{id}")
    public Policy findById(@PathVariable Long id) {
        return policyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Policy " + id + " not found"));
    }

    @GetMapping("/policyholder/{policyHolderId}")
    public List<Policy> findByPolicyHolder(@PathVariable Long policyHolderId) {
        return policyRepository.findByPolicyHolderId(policyHolderId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Policy create(@Valid @RequestBody Policy policy) {
        return policyRepository.save(policy);
    }

    @PatchMapping("/{id}/status")
    public Policy updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Policy policy = findById(id);
        policy.setStatus(Policy.PolicyStatus.valueOf(body.get("status")));
        return policyRepository.save(policy);
    }

    @GetMapping("/{id}/premium")
    public Map<String, Object> premiumSummary(@PathVariable Long id) {
        Policy policy = findById(id);
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("policyId", policy.getId());
        summary.put("coverageType", policy.getCoverageType());
        summary.put("premiumAmount", policy.getPremiumAmount());
        summary.put("deductible", policy.getDeductible());
        summary.put("status", policy.getStatus());
        return summary;
    }
}
