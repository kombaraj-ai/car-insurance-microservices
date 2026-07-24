package com.carinsurance.customers.web;

import com.carinsurance.customers.model.PolicyHolder;
import com.carinsurance.customers.model.Vehicle;
import com.carinsurance.customers.repository.PolicyHolderRepository;
import com.carinsurance.customers.repository.VehicleRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/policyholders/{policyHolderId}/vehicles")
public class VehicleController {

    private final PolicyHolderRepository policyHolderRepository;
    private final VehicleRepository vehicleRepository;

    public VehicleController(PolicyHolderRepository policyHolderRepository, VehicleRepository vehicleRepository) {
        this.policyHolderRepository = policyHolderRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping
    public List<Vehicle> findByPolicyHolder(@PathVariable Long policyHolderId) {
        return vehicleRepository.findByPolicyHolderId(policyHolderId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicle addVehicle(@PathVariable Long policyHolderId, @Valid @RequestBody Vehicle vehicle) {
        PolicyHolder policyHolder = policyHolderRepository.findById(policyHolderId)
            .orElseThrow(() -> new ResourceNotFoundException("PolicyHolder " + policyHolderId + " not found"));
        vehicle.setPolicyHolder(policyHolder);
        return vehicleRepository.save(vehicle);
    }
}
