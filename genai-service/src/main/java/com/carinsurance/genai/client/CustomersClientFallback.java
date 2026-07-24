package com.carinsurance.genai.client;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomersClientFallback implements CustomersClient {

    @Override
    public PolicyHolderDto findById(Long id) {
        return new PolicyHolderDto(id, "Unavailable", "", null, List.of());
    }
}
