package com.itmonitoring.apigateway;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiGatewayRouteTests {

    private static final AtomicReference<String> downstreamPath = new AtomicReference<>();
    private static final AtomicReference<String> downstreamMethod = new AtomicReference<>();
    private static final HttpServer downstream = startDownstream();

    @Value("${local.server.port}")
    private int gatewayPort;

    private final HttpClient client = HttpClient.newHttpClient();

    @DynamicPropertySource
    static void pointRoutesToMockDownstream(DynamicPropertyRegistry registry) {
        String uri = "http://127.0.0.1:" + downstream.getAddress().getPort();
        registry.add("MONITORING_SERVICE_URI", () -> uri);
        registry.add("DETECTION_SERVICE_URI", () -> uri);
        registry.add("NOTIFICATION_SERVICE_URI", () -> uri);
        registry.add("AI_AGENT_SERVICE_URI", () -> uri);
        registry.add("REMEDIATION_SERVICE_URI", () -> uri);
    }

    @AfterAll
    static void stopDownstream() {
        downstream.stop(0);
    }

    @Test
    void routesMonitoringAndPreservesItsApiPrefixAndMethod() throws Exception {
        HttpResponse<String> response = request("POST", "/api/logs?limit=5", "{\"message\":\"test\"}");
        assertResponse(response, 200, "POST", "/api/logs?limit=5");
    }

    @Test
    void stripsApiPrefixForDetection() throws Exception {
        assertResponse(request("GET", "/api/incidents", null), 200, "GET", "/incidents");
    }

    @Test
    void routesNotificationPatchWithoutChangingItsContract() throws Exception {
        assertResponse(request("PATCH", "/api/notifications/42/read", null), 200,
                "PATCH", "/api/notifications/42/read");
    }

    @Test
    void stripsApiPrefixForAiDecisions() throws Exception {
        assertResponse(request("GET", "/api/decisions", null), 200, "GET", "/decisions");
    }

    @Test
    void stripsApiPrefixForRemediationActions() throws Exception {
        assertResponse(request("POST", "/api/actions/42/approve", ""), 200,
                "POST", "/actions/42/approve");
    }

    @Test
    void exposesActuatorHealth() throws Exception {
        HttpResponse<String> response = request("GET", "/actuator/health", null);
        org.junit.jupiter.api.Assertions.assertEquals(200, response.statusCode());
        org.junit.jupiter.api.Assertions.assertTrue(response.body().contains("\"status\":\"UP\""));
    }

    @Test
    void permitsConfiguredReactCorsPreflight() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl() + "/api/logs"))
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "POST")
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody()).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        org.junit.jupiter.api.Assertions.assertTrue(response.statusCode() >= 200 && response.statusCode() < 300);
        org.junit.jupiter.api.Assertions.assertEquals("http://localhost:5173",
                response.headers().firstValue("Access-Control-Allow-Origin").orElse(null));
    }

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        HttpRequest.BodyPublisher publisher = body == null || body.isEmpty()
                ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body);
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl() + path))
                .method(method, publisher).header("Content-Type", "application/json").build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private void assertResponse(HttpResponse<String> response, int expectedStatus,
                                String expectedMethod, String expectedPath) {
        org.junit.jupiter.api.Assertions.assertEquals(expectedStatus, response.statusCode());
        org.junit.jupiter.api.Assertions.assertTrue(response.body().contains("\"method\":\"" + expectedMethod + "\""));
        org.junit.jupiter.api.Assertions.assertTrue(response.body().contains("\"path\":\"" + expectedPath + "\""));
    }

    private String baseUrl() {
        return "http://127.0.0.1:" + gatewayPort;
    }

    private static HttpServer startDownstream() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", exchange -> {
                downstreamPath.set(exchange.getRequestURI().toString());
                downstreamMethod.set(exchange.getRequestMethod());
                byte[] response = ("{\"path\":\"" + escape(downstreamPath.get())
                        + "\",\"method\":\"" + downstreamMethod.get() + "\"}")
                        .getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.length);
                try (var output = exchange.getResponseBody()) {
                    output.write(response);
                }
            });
            server.start();
            return server;
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
