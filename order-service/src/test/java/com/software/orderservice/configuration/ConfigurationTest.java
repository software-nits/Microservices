package com.software.orderservice.configuration;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ConfigurationTest {
    private final Configuration configuration = new Configuration();

    @Test
    void createsRestTemplate() {
        assertInstanceOf(RestTemplate.class, configuration.getRestTemplate());
    }

    @Test
    void createsWebClient() {
        WebClient webClient = configuration.webClient();

        assertNotNull(webClient);
    }
}
