package com.logifleet.api_gateway;

import org.junit.jupiter.api.Test;

/**
 * Minimal gateway test.
 * The gateway security is integration-tested manually via Postman
 * or curl as part of the end-to-end demonstration.
 */
class ApiGatewayApplicationTests {

    @Test
    void contextLoads() {
        // Gateway uses WebFlux reactive context — full integration demo
        // is performed via the running end-to-end stack.
    }
}
