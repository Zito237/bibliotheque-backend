package com.example.bibliotheque_backend;

import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * Test configuration that provides mock beans for testing.
 * This allows the application context to load without requiring
 * external services like email server.
 */
@TestConfiguration
public class TestMockConfig {

    /**
     * Provides a mock JavaMailSender bean for testing.
     * This avoids the need for an actual mail server during tests.
     */
    @Bean
    @Primary
    public JavaMailSender javaMailSender() {
        return Mockito.mock(JavaMailSender.class);
    }
}
