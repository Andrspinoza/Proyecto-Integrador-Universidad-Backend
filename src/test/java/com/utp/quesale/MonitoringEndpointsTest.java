package com.utp.quesale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "management.server.port=0",
        "spring.datasource.url=jdbc:h2:mem:monitoring;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.auth.jwt-secret=una-clave-de-pruebas-de-al-menos-32-bytes"
})
class MonitoringEndpointsTest {

    @Autowired
    private Environment environment;

    private HttpResponse<String> get(String portProperty, String path) throws Exception {
        String port = environment.getProperty(portProperty);
        return HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @DisplayName("El puerto de gestión informa la salud de la aplicación y de la base de datos")
    void healthIsUp() throws Exception {
        HttpResponse<String> response = get("local.management.port", "/actuator/health");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"status\":\"UP\""));
        assertTrue(response.body().contains("\"db\""));
    }

    @Test
    @DisplayName("Las métricas se publican en formato Prometheus")
    void prometheusMetricsArePublished() throws Exception {
        get("local.server.port", "/api/v1/universities");

        HttpResponse<String> response = get("local.management.port", "/actuator/prometheus");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("jvm_memory_used_bytes"));
        assertTrue(response.body().contains("http_server_requests_seconds_bucket"));
    }

    @Test
    @DisplayName("Los endpoints de gestión no se publican en el puerto de la API")
    void actuatorIsNotExposedOnTheApiPort() throws Exception {
        assertNotEquals(200, get("local.server.port", "/actuator/health").statusCode());
    }
}
