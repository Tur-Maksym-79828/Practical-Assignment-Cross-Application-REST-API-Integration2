package com.mtrxxp.officecorner;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Runs the client against a real HTTP server that plays the partner. */
class PartnerClientTests {

    HttpServer server;
    volatile int status = 200;
    volatile String body = "[]";
    volatile long delayMillis;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/api/products", exchange -> {
            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private ExternalProducts fetch() {
        String url = "http://localhost:" + server.getAddress().getPort() + "/api/products";
        return new PartnerClient(new PartnerProperties("Partner", url,
                Duration.ofMillis(500), Duration.ofMillis(500))).fetchProducts();
    }

    @Test
    void readsProductsAndIgnoresUnknownFields() {
        body = "[{\"id\":7,\"name\":\"Lamp\",\"price\":10.50,\"currency\":\"EUR\",\"quantity\":2,\"color\":\"red\"}]";
        ExternalProducts result = fetch();
        assertThat(result.available()).isTrue();
        assertThat(result.products()).singleElement().satisfies(p -> {
            assertThat(p.name()).isEqualTo("Lamp");
            assertThat(p.price()).isEqualByComparingTo("10.5");
        });
    }

    @Test
    void serverErrorMeansUnavailable() {
        status = 500;
        assertUnavailable(fetch());
    }

    @Test
    void invalidJsonMeansUnavailable() {
        body = "<html>Service is starting</html>";
        assertUnavailable(fetch());
    }

    @Test
    void slowResponseMeansUnavailable() {
        delayMillis = 2000;
        assertUnavailable(fetch());
    }

    @Test
    void refusedConnectionMeansUnavailable() {
        server.stop(0);
        assertUnavailable(fetch());
    }

    private static void assertUnavailable(ExternalProducts result) {
        assertThat(result.available()).isFalse();
        assertThat(result.message()).isNotBlank();
        assertThat(result.products()).isEmpty();
    }
}
