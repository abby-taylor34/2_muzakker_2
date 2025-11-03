package com.mimicry.Notifications;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: Abby Taylor
 * @Date: 11/03/2025 (latest version)
 *
 * JacksonConfig is a class used to help parse the JavaTimeModule into the JSON easier.
 * This makes it so there is no Jackson configuration error when parsing the Date.
 */
@Configuration
public class JacksonConfig {
    /*
    The mapper is configured with the JavaTimeModule so the parsing works during
    processing and deployment.
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }
}

