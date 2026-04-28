package com.loanapplication.loan_origination_system.config;

import com.loanapplication.loan_origination_system.entity.Agent;
import com.loanapplication.loan_origination_system.repository.AgentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Profile("dev")
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedAgents(AgentRepository agentRepository) {
        return args -> {
            if (agentRepository.count() > 0) {
                return;
            }
            Agent regionalManager = agentRepository.save(new Agent("Regional Manager", "+910000000001", false, null));
            Agent seniorAgent = agentRepository.save(new Agent("Senior Agent", "+910000000002", true, regionalManager));
            agentRepository.save(new Agent("Field Agent A", "+910000000003", true, seniorAgent));
            agentRepository.save(new Agent("Field Agent B", "+910000000004", true, seniorAgent));
        };
    }
}
