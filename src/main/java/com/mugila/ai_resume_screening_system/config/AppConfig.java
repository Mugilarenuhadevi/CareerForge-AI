package com.mugila.ai_resume_screening_system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    /*
     * RestTemplate used for Ollama calls.
     *  - connect timeout: fail fast when Ollama is not running
     *  - read timeout: small local models can still take a while
     */
    @Bean
    public RestTemplate restTemplate(
            @Value("${ollama.connect-timeout-ms:3000}") int connectTimeoutMs,
            @Value("${ollama.read-timeout-ms:180000}") int readTimeoutMs) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);

        return new RestTemplate(factory);
    }
}
