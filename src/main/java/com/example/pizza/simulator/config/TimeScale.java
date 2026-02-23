package com.example.pizza.simulator.config;

import java.time.Duration;

public record TimeScale(Duration unit) {

    public static final TimeScale MINUTES = new TimeScale(Duration.ofMinutes(1));
    public static final TimeScale SECONDS = new TimeScale(Duration.ofSeconds(1));

    public Duration duration(long amount) {
        return unit.multipliedBy(amount);
    }
}
