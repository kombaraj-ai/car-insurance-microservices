package com.carinsurance.genai.client;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ClaimDto(
    Long id,
    String status,
    LocalDate incidentDate,
    LocalDate filedDate,
    String description,
    BigDecimal estimatedDamageAmount,
    BigDecimal payoutAmount
) {
}
