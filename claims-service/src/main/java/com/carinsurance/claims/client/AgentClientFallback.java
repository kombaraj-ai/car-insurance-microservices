package com.carinsurance.claims.client;

import org.springframework.stereotype.Component;

@Component
public class AgentClientFallback implements AgentClient {

    @Override
    public AgentDto findById(Long id) {
        return new AgentDto(id, "Unavailable", "Agent", null);
    }
}
