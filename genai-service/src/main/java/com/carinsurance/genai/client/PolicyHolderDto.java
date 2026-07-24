package com.carinsurance.genai.client;

import java.util.List;

public record PolicyHolderDto(Long id, String firstName, String lastName, String email, List<VehicleDto> vehicles) {
}
