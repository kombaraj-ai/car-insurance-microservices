package com.carinsurance.claims.repository;

import com.carinsurance.claims.model.Claim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByPolicyHolderId(Long policyHolderId);

    List<Claim> findByAgentId(Long agentId);
}
