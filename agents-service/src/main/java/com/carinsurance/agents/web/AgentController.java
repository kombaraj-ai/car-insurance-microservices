package com.carinsurance.agents.web;

import com.carinsurance.agents.model.Agent;
import com.carinsurance.agents.repository.AgentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/agents")
public class AgentController {

    private final AgentRepository agentRepository;

    public AgentController(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    @GetMapping
    public List<Agent> findAll(@RequestParam(required = false) String state,
                                @RequestParam(required = false) Agent.ProductLine productLine) {
        List<Agent> agents = agentRepository.findAll();
        if (state != null) {
            agents = agents.stream().filter(a -> a.getLicensedStates().contains(state)).toList();
        }
        if (productLine != null) {
            agents = agents.stream().filter(a -> a.getProductLines().contains(productLine)).toList();
        }
        return agents;
    }

    @GetMapping("/{id}")
    public Agent findById(@PathVariable Long id) {
        return agentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Agent " + id + " not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Agent create(@Valid @RequestBody Agent agent) {
        return agentRepository.save(agent);
    }
}
