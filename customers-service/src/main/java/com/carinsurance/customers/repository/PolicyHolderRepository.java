package com.carinsurance.customers.repository;

import com.carinsurance.customers.model.PolicyHolder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyHolderRepository extends JpaRepository<PolicyHolder, Long> {
}
