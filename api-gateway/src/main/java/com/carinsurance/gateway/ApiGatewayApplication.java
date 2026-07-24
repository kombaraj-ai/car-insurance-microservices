package com.carinsurance.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @RestController
    static class FallbackController {

        @RequestMapping("/fallback")
        @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
        public String fallback() {
            return "A downstream car insurance service is temporarily unavailable. Please try again shortly.";
        }
    }
}
