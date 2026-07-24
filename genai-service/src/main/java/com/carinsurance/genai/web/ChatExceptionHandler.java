package com.carinsurance.genai.web;

import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ChatExceptionHandler {

    @ExceptionHandler(NonTransientAiException.class)
    public ResponseEntity<ChatResponse> handleAiFailure(NonTransientAiException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
            .body(new ChatResponse("The AI model is unavailable (check that OPENAI_API_KEY is set to a valid key)."));
    }
}
