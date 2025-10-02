package com.samplesolutiondev.sample_solution_dev.config;

import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Configuration
@ConfigurationProperties(prefix = "pubsub")
@Data
public class PubSubConfig {

    private Map<String, String> subscriptions = Map.of(
        "adt", "adt-subscription-name",
        "orm", "orm-subscription-name",
        "oru", "oru-subscription-name"
    );
}