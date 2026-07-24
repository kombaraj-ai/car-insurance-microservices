package com.carinsurance.claims.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "agents-service", fallback = AgentClientFallback.class)
public interface AgentClient {

    @GetMapping("/agents/{id}")
    AgentDto findById(@PathVariable("id") Long id);
}
