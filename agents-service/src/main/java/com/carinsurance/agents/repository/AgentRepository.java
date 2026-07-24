package com.carinsurance.agents.repository;

import com.carinsurance.agents.model.Agent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentRepository extends JpaRepository<Agent, Long> {
}
