package com.carinsurance.customers.repository;

import com.carinsurance.customers.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByPolicyHolderId(Long policyHolderId);
}
