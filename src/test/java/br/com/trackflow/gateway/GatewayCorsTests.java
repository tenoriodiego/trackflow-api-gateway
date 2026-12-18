
package br.com.trackflow.gateway;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
                "spring.security.oauth2.resourceserver.jwt.secret-key=test-secret-key-with-at-least-32-characters",
                "AUTH_SERVICE_URL=http://localhost:18081",
                "ORDER_SERVICE_URL=http://localhost:18082",
                "DELIVERY_SERVICE_URL=http://localhost:18083"
})
class GatewayCorsTests {

        @Value("${local.server.port}")
        private int port;

        private WebTestClient webTestClient;

        @BeforeEach
        void setUp() {
                webTestClient = WebTestClient.bindToServer()
                                .baseUrl("http://localhost:" + port)
                                .build();
        }

        private WebTestClient.ResponseSpec preflight(String origin) {
                return webTestClient.options()
                                .uri("/order/api/orders")
                                .header(HttpHeaders.ORIGIN, origin)
                                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
                                                "authorization,content-type")
                                .exchange();
        }

        @Test
        void preflightFromGitHubPagesIsAccepted() {
                preflight("https://tenoriodiego.github.io")
                                .expectStatus().isOk()
                                .expectHeader().valueEquals(
                                                HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                                                "https://tenoriodiego.github.io")
                                .expectHeader().value(
                                                HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS,
                                                headers -> org.assertj.core.api.Assertions.assertThat(headers)
                                                                .containsIgnoringCase("Authorization")
                                                                .containsIgnoringCase("Content-Type"))
                                .expectHeader().value(
                                                HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
                                                methods -> org.assertj.core.api.Assertions.assertThat(methods)
                                                                .contains("GET", "POST", "PUT", "PATCH",
                                                                                "DELETE", "OPTIONS"));
        }

        @Test
        void preflightFromLocalhostIsAccepted() {
                preflight("http://localhost:5173")
                                .expectStatus().isOk()
                                .expectHeader().valueEquals(
                                                HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                                                "http://localhost:5173");
        }

        @Test
        void preflightFromUnauthorizedOriginGetsNoCorsAuthorization() {
                preflight("https://origem-nao-autorizada.example.com")
                                .expectHeader().doesNotExist(
                                                HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
        }

        @Test
        void protectedRouteStillRequiresJwt() {
                webTestClient.get()
                                .uri("/order/api/orders")
                                .header(HttpHeaders.ORIGIN, "https://tenoriodiego.github.io")
                                .exchange()
                                .expectStatus().isUnauthorized();
        }
}
