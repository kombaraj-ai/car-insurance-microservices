package com.carinsurance.claims.client;

public record AgentDto(
    Long id,
    String firstName,
    String lastName,
    String email
) {
}
