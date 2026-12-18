
package br.com.trackflow.gateway;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
                "spring.security.oauth2.resourceserver.jwt.secret-key=test-secret-key-with-at-least-32-characters",
                "AUTH_SERVICE_URL=http://localhost:18081",
                "ORDER_SERVICE_URL=http://localhost:18082",
                "DELIVERY_SERVICE_URL=http://localhost:18083"
})
class GatewaySecurityTests {

        private static final String SECRET = "test-secret-key-with-at-least-32-characters";

        @Value("${local.server.port}")
        private int port;

        private WebTestClient webTestClient;

        @BeforeEach
        void setUp() {
                webTestClient = WebTestClient.bindToServer()
                                .baseUrl("http://localhost:" + port)
                                .build();
        }

        private String validToken() throws Exception {
                SecretKey key = new SecretKeySpec(
                                SECRET.getBytes(StandardCharsets.UTF_8),
                                "HmacSHA256");

                JWTClaimsSet claims = new JWTClaimsSet.Builder()
                                .subject("hexe.teste@example.com")
                                .claim("userId", 1L)
                                .issueTime(Date.from(Instant.now()))
                                .expirationTime(Date.from(Instant.now().plusSeconds(3600)))
                                .build();

                SignedJWT jwt = new SignedJWT(
                                new JWSHeader(JWSAlgorithm.HS256), claims);

                jwt.sign(new MACSigner(key));

                return jwt.serialize();
        }

        @Test
        void publicLoginRouteIsNotBlockedBySecurity() {
                webTestClient.post()
                                .uri("/auth/api/auth/login")
                                .exchange()
                                .expectStatus()
                                .value(status -> assertThat(status)
                                                .isNotEqualTo(HttpStatus.UNAUTHORIZED.value()));
        }

        @Test
        void protectedRouteWithoutTokenReturns401() {
                webTestClient.get()
                                .uri("/order/api/orders")
                                .exchange()
                                .expectStatus()
                                .isUnauthorized();
        }

        @Test
        void protectedRouteWithInvalidTokenReturns401() {
                webTestClient.get()
                                .uri("/order/api/orders")
                                .header("Authorization", "Bearer token-invalido")
                                .exchange()
                                .expectStatus()
                                .isUnauthorized();
        }

        @Test
        void protectedRouteWithValidHs256TokenPassesSecurity() throws Exception {
                webTestClient.get()
                                .uri("/order/api/orders")
                                .header("Authorization", "Bearer " + validToken())
                                .exchange()
                                .expectStatus()
                                .value(status -> assertThat(status)
                                                .isNotEqualTo(HttpStatus.UNAUTHORIZED.value()));
        }

        @Test
        void meRouteStaysProtected() {
                webTestClient.get()
                                .uri("/auth/api/auth/me")
                                .exchange()
                                .expectStatus()
                                .isUnauthorized();
        }
}
