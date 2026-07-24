package com.carinsurance.claims.client;

public record PolicyDto(
    Long id,
    String policyNumber,
    Long policyHolderId,
    Long vehicleId,
    String coverageType,
    String status
) {
}
