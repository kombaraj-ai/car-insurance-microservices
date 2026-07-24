package com.carinsurance.policies.repository;

import com.carinsurance.policies.model.Policy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PolicyRepository extends JpaRepository<Policy, Long> {

    List<Policy> findByPolicyHolderId(Long policyHolderId);
}
