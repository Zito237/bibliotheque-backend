package com.example.bibliotheque_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Integration test for the BibliothequeBackend application.
 * Imports TestMockConfig to provide mock beans for testing.
 */
@SpringBootTest(classes = {BibliothequeBackendApplication.class, TestMockConfig.class})
class BibliothequeBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
