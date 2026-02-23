package com.example.pizza.simulator.config;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SimulatorConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public TimeScale timeScale() {
        return TimeScale.MINUTES;
    }

    @Bean
    public int numberOfCooks(@Value("${pizza.kitchen.cooks:3}") int cooks) {
        return cooks;
    }
}
