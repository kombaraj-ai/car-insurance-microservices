package com.carinsurance.genai.web;

import com.carinsurance.genai.client.ClaimsClient;
import com.carinsurance.genai.client.CustomersClient;
import com.carinsurance.genai.client.PoliciesClient;
import com.carinsurance.genai.client.PolicyHolderDto;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Stateless LLM orchestration layer: no owned datastore, just Feign calls into
 * customers/policies/claims-service plus a prompt to the configured chat model.
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatClient chatClient;
    private final CustomersClient customersClient;
    private final PoliciesClient policiesClient;
    private final ClaimsClient claimsClient;

    public ChatController(ChatClient chatClient, CustomersClient customersClient,
                           PoliciesClient policiesClient, ClaimsClient claimsClient) {
        this.chatClient = chatClient;
        this.customersClient = customersClient;
        this.policiesClient = policiesClient;
        this.claimsClient = claimsClient;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String reply = chatClient.prompt()
            .user(request.message())
            .call()
            .content();
        return new ChatResponse(reply);
    }

    @PostMapping("/policyholders/{policyHolderId}")
    public ChatResponse chatAboutPolicyHolder(@PathVariable Long policyHolderId, @RequestBody ChatRequest request) {
        PolicyHolderDto policyHolder = customersClient.findById(policyHolderId);
        var policies = policiesClient.findByPolicyHolder(policyHolderId);
        var claims = claimsClient.findByPolicyHolder(policyHolderId);

        String context = """
            Policyholder: %s %s (%s)
            Vehicles: %s
            Policies: %s
            Claims: %s
            """.formatted(policyHolder.firstName(), policyHolder.lastName(), policyHolder.email(),
                policyHolder.vehicles(), policies, claims);

        String reply = chatClient.prompt()
            .system(s -> s.text("Context about this policyholder:\n{context}").param("context", context))
            .user(request.message())
            .call()
            .content();

        return new ChatResponse(reply);
    }
}
