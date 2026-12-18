
package br.com.trackflow.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.security.oauth2.resourceserver.jwt.secret-key=test-secret-key-with-at-least-32-characters",
        "AUTH_SERVICE_URL=http://localhost:18081",
        "ORDER_SERVICE_URL=http://localhost:18082",
        "DELIVERY_SERVICE_URL=http://localhost:18083"
})
class ApiGatewayApplicationTests {

    @Test
    void contextLoads() {
    }
}
