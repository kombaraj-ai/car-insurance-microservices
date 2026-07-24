package com.carinsurance.genai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableFeignClients
public class GenaiServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GenaiServiceApplication.class, args);
    }

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder
            .defaultSystem("""
                You are a helpful assistant for a car insurance company. Answer questions about
                policy coverage and claim status using only the context you are given. If the
                context does not contain the answer, say so plainly and suggest contacting an agent.
                Keep answers concise.
                """)
            .build();
    }
}
