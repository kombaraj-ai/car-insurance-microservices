package com.carinsurance.customers.web;

import com.carinsurance.customers.model.PolicyHolder;
import com.carinsurance.customers.repository.PolicyHolderRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/policyholders")
public class PolicyHolderController {

    private final PolicyHolderRepository policyHolderRepository;

    public PolicyHolderController(PolicyHolderRepository policyHolderRepository) {
        this.policyHolderRepository = policyHolderRepository;
    }

    @GetMapping
    public List<PolicyHolder> findAll() {
        return policyHolderRepository.findAll();
    }

    @GetMapping("/{id}")
    public PolicyHolder findById(@PathVariable Long id) {
        return policyHolderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("PolicyHolder " + id + " not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PolicyHolder create(@Valid @RequestBody PolicyHolder policyHolder) {
        return policyHolderRepository.save(policyHolder);
    }

    @PutMapping("/{id}")
    public PolicyHolder update(@PathVariable Long id, @Valid @RequestBody PolicyHolder update) {
        PolicyHolder existing = findById(id);
        existing.setFirstName(update.getFirstName());
        existing.setLastName(update.getLastName());
        existing.setAddress(update.getAddress());
        existing.setCity(update.getCity());
        existing.setState(update.getState());
        existing.setZip(update.getZip());
        existing.setPhone(update.getPhone());
        existing.setEmail(update.getEmail());
        existing.setDateOfBirth(update.getDateOfBirth());
        existing.setLicenseNumber(update.getLicenseNumber());
        return policyHolderRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        policyHolderRepository.delete(findById(id));
    }
}
