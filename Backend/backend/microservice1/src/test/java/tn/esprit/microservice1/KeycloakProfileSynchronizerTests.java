package tn.esprit.microservice1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.microservice1.services.KeycloakProfileSynchronizer;

class KeycloakProfileSynchronizerTests {
    private final ObjectMapper json = new ObjectMapper();
    private final String subject = UUID.randomUUID().toString();
    private final AtomicInteger writes = new AtomicInteger();
    private final AtomicReference<Map<?, ?>> update = new AtomicReference<>();
    private Object existingProfileId;
    private HttpServer server;
    private String base;
    private KeycloakProfileSynchronizer synchronizer;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        base = "http://127.0.0.1:" + server.getAddress().getPort();
        server.createContext("/realms/sakani/protocol/openid-connect/token", exchange -> respond(exchange, 200, "{\"access_token\":\"test-service-token\"}"));
        server.createContext("/admin/realms/sakani/users/" + subject, exchange -> {
            if (exchange.getRequestMethod().equals("PUT")) {
                writes.incrementAndGet();
                update.set(json.readValue(exchange.getRequestBody(), Map.class));
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
            } else {
                Map<String, Object> attributes = new java.util.LinkedHashMap<>();
                attributes.put("autre", List.of("conserve"));
                if (existingProfileId != null) attributes.put("profile_id", existingProfileId);
                respond(exchange, 200, json.writeValueAsString(Map.of("id", subject, "email", "alice@example.test", "emailVerified", true, "attributes", attributes)));
            }
        });
        server.start();
        synchronizer = new KeycloakProfileSynchronizer(base, "sakani", "test-client", "test-secret");
    }

    @AfterEach
    void stopServer() { server.stop(0); }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    @Test
    void writesOnlyAttributesAndPreservesExistingOnes() {
        synchronizer.synchronize(base + "/realms/sakani", subject, "alice@example.test", 42L);
        assertThat(writes.get()).isEqualTo(1);
        assertThat(update.get()).hasSize(1);
        Map<?, ?> attributes = (Map<?, ?>) update.get().get("attributes");
        assertThat(attributes.get("autre")).isEqualTo(List.of("conserve"));
        assertThat(attributes.get("profile_id")).isEqualTo(List.of("42"));
    }

    @Test
    void refusesToOverwriteExistingDifferentIdentity() {
        existingProfileId = List.of("99");
        assertThatThrownBy(() -> synchronizer.synchronize(base + "/realms/sakani", subject, "alice@example.test", 42L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
        assertThat(writes.get()).isZero();
    }

    @Test
    void doesNotRewriteAnAlreadySynchronizedAccount() {
        existingProfileId = List.of("42");
        synchronizer.synchronize(base + "/realms/sakani", subject, "alice@example.test", 42L);
        assertThat(writes.get()).isZero();
    }
}


