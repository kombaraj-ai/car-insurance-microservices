package com.carinsurance.genai.client;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyDto(
    Long id,
    String policyNumber,
    String coverageType,
    BigDecimal premiumAmount,
    BigDecimal deductible,
    String status,
    LocalDate effectiveDate,
    LocalDate expirationDate
) {
}
