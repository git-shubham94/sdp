package com.logifleet.auth_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Context load test — verifies the auth-service application starts up
 * correctly with all beans wired.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "app.jwt.secret=TestSecretKeyForJWTTestingPurposesOnly2026",
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false"
})
class AuthServiceApplicationTests {

    @Test
    void contextLoads() {
        // Verifies that the Spring context starts without errors
    }
}
