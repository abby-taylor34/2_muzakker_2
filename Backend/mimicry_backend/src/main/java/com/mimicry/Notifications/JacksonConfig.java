package com.mimicry.Notifications;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * JacksonConfig is a class used to help parse the JavaTimeModule into the JSON easier.
 * This makes it so there is no Jackson configuration error when parsing the Date.
 */
@Configuration
public class JacksonConfig {
    //the mapper is configured with the JavaTimeModule so the parsing works
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }
}

