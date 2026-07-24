package com.carinsurance.claims.client;

import org.springframework.stereotype.Component;

/**
 * Used when policies-service is unreachable or its circuit breaker is open.
 * Lets claims-service degrade gracefully instead of failing the whole request.
 */
@Component
public class PolicyClientFallback implements PolicyClient {

    @Override
    public PolicyDto findById(Long id) {
        return new PolicyDto(id, "UNAVAILABLE", null, null, "UNKNOWN", "UNKNOWN");
    }
}
