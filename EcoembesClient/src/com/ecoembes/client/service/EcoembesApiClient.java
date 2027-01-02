package com.ecoembes.client.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.ecoembes.client.config.ClientConfig;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class EcoembesApiClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    private String authToken;

    public EcoembesApiClient() {
        this.baseUrl = ClientConfig.BASE_URL;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(ClientConfig.REQUEST_TIMEOUT)
                .build();
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    // --- Gestión del token (para Alena) ---
    public void setAuthToken(String token) {
        this.authToken = token;
    }

    public void clearAuthToken() {
        this.authToken = null;
    }

    public boolean hasToken() {
        return authToken != null && !authToken.isBlank();
    }

    // --- 1. Autenticación (para Alena) ---
    public String login(String email, String password) {
        Map<String, String> body = Map.of("email", email, "password", password);
        HttpResponse<String> response = sendPost("/login", body, false);
        try {
            Map<String, Object> map = objectMapper.readValue(response.body(), new TypeReference<>() {});
            String token = (String) map.get("token");
            setAuthToken(token);
            return token;
        } catch (Exception e) {
            throw new ApiException(response.statusCode(), "Error leyendo el token del servidor.");
        }
    }

    public void logout() {
        sendPost("/logout", Map.of(), true);
        clearAuthToken();
    }

    // --- 2. Contenedores y consultas (para Ainare) ---
    public String createDumpster(String id, String address, String postalCode, int initialCapacity) {
        Map<String, Object> body = Map.of(
                "id", id,
                "address", address,
                "postalCode", postalCode,
                "initialCapacity", initialCapacity
        );
        return sendPost("/dumpsters", body, true).body();
    }

    public String getDumpsterUsage(String dumpsterId, LocalDate startDate, LocalDate endDate) {
        String path = String.format("/dumpsters/%s/usage?startDate=%s&endDate=%s",
                dumpsterId, startDate, endDate);
        return sendGet(path, true).body();
    }

    public String getDumpstersStatus(String postalCode, LocalDate date) {
        String path = String.format("/dumpsters/status?postalCode=%s&date=%s",
                postalCode, date);
        return sendGet(path, true).body();
    }

    // --- 3. Capacidad y asignaciones (para Oihane) ---
    public String getPlantCapacity(String plantId, LocalDate date) {
        String path = String.format("/plants/%s/capacity?date=%s", plantId, date);
        return sendGet(path, true).body();
    }

    public String createAssignment(String plantId, LocalDate date, List<String> dumpsterIds) {
        Map<String, Object> body = Map.of(
                "plantId", plantId,
                "date", date.toString(),
                "dumpsterIds", dumpsterIds
        );
        return sendPost("/assignments", body, true).body();
    }

    public void confirmAssignment(String assignmentId) {
        sendPost("/assignments/" + assignmentId + "/confirm", Map.of(), true);
    }

    // --- Métodos internos de envío HTTP y control de errores ---
    private HttpResponse<String> sendGet(String path, boolean authenticated) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(ClientConfig.REQUEST_TIMEOUT)
                .GET();

        if (authenticated && hasToken()) {
            builder.header("Authorization", "Bearer " + authToken);
        }
        return execute(builder.build());
    }

    private HttpResponse<String> sendPost(String path, Object body, boolean authenticated) {
        try {
            String json = objectMapper.writeValueAsString(body);
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(ClientConfig.REQUEST_TIMEOUT)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json));

            if (authenticated && hasToken()) {
                builder.header("Authorization", "Bearer " + authToken);
            }
            return execute(builder.build());
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(0, "Error preparando la petición JSON: " + e.getMessage());
        }
    }

    private HttpResponse<String> execute(HttpRequest request) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                return response;
            }
            throw new ApiException(status, buildErrorMessage(status));
        } catch (ApiException e) {
            throw e;
        } catch (IOException | InterruptedException e) {
            throw new ApiException(503, "No se pudo conectar con el servidor central (" + baseUrl + "). Comprueba que está encendido.");
        }
    }

    private String buildErrorMessage(int status) {
        return switch (status) {
            case 400 -> "Datos inválidos (400). Revisa los campos introducidos.";
            case 401 -> "Sesión no válida o caducada (401). Vuelve a iniciar sesión.";
            case 404 -> "Recurso o fecha no encontrada (404).";
            case 409 -> "Conflicto (409): duplicado o capacidad insuficiente.";
            case 503 -> "Servicio no disponible (503): la planta externa o el servidor no responde.";
            default -> "Error del servidor (" + status + ").";
        };
    }
}