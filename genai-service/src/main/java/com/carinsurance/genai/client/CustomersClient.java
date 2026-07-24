package com.carinsurance.genai.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customers-service", fallback = CustomersClientFallback.class)
public interface CustomersClient {

    @GetMapping("/policyholders/{id}")
    PolicyHolderDto findById(@PathVariable("id") Long id);
}
