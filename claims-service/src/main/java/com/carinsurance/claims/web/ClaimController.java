package com.carinsurance.claims.web;

import com.carinsurance.claims.client.AgentClient;
import com.carinsurance.claims.client.AgentDto;
import com.carinsurance.claims.client.PolicyClient;
import com.carinsurance.claims.client.PolicyDto;
import com.carinsurance.claims.model.Claim;
import com.carinsurance.claims.repository.ClaimRepository;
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

/**
 * Every claim fan-outs to policies-service (and optionally agents-service) via Feign.
 * Both clients are wired with circuit-breaker fallbacks (see the client package) so a
 * downstream outage degrades the claim record instead of failing the whole request -
 * the main resilience pattern this service is meant to demonstrate.
 */
@RestController
@RequestMapping("/claims")
public class ClaimController {

    private final ClaimRepository claimRepository;
    private final PolicyClient policyClient;
    private final AgentClient agentClient;

    public ClaimController(ClaimRepository claimRepository, PolicyClient policyClient, AgentClient agentClient) {
        this.claimRepository = claimRepository;
        this.policyClient = policyClient;
        this.agentClient = agentClient;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Claim create(@Valid @RequestBody Claim claim) {
        PolicyDto policy = policyClient.findById(claim.getPolicyId());
        claim.setPolicyHolderId(policy.policyHolderId() != null ? policy.policyHolderId() : claim.getPolicyHolderId());
        claim.setVehicleId(policy.vehicleId() != null ? policy.vehicleId() : claim.getVehicleId());
        return claimRepository.save(claim);
    }

    @GetMapping("/{id}")
    public Claim findById(@PathVariable Long id) {
        return claimRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Claim " + id + " not found"));
    }

    @GetMapping("/policyholder/{policyHolderId}")
    public List<Claim> findByPolicyHolder(@PathVariable Long policyHolderId) {
        return claimRepository.findByPolicyHolderId(policyHolderId);
    }

    @PatchMapping("/{id}/status")
    public Claim updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Claim claim = findById(id);
        claim.setStatus(Claim.ClaimStatus.valueOf(body.get("status")));
        if (body.containsKey("payoutAmount")) {
            claim.setPayoutAmount(new java.math.BigDecimal(body.get("payoutAmount")));
        }
        return claimRepository.save(claim);
    }

    @GetMapping("/{id}/timeline")
    public Map<String, Object> timeline(@PathVariable Long id) {
        Claim claim = findById(id);
        AgentDto agent = claim.getAgentId() != null ? agentClient.findById(claim.getAgentId()) : null;
        Map<String, Object> timeline = new LinkedHashMap<>();
        timeline.put("claimId", claim.getId());
        timeline.put("filedDate", claim.getFiledDate());
        timeline.put("incidentDate", claim.getIncidentDate());
        timeline.put("status", claim.getStatus());
        timeline.put("assignedAgent", agent);
        return timeline;
    }
}
