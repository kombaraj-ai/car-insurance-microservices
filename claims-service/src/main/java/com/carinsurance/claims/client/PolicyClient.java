package com.carinsurance.claims.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "policies-service", fallback = PolicyClientFallback.class)
public interface PolicyClient {

    @GetMapping("/policies/{id}")
    PolicyDto findById(@PathVariable("id") Long id);
}
