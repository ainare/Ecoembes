package com.ecoembes.external;

import java.net.URI;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PlantGatewayFactory {

    private final String plasSbBaseUrl;
    private final String contSocketHost;
    private final int contSocketPort;
    private final long timeoutMs;

    public PlantGatewayFactory(
            @Value("${ecoembes.plants.plas-sb.base-url}") String plasSbBaseUrl,
            @Value("${ecoembes.plants.cont-socket.host}") String contSocketHost,
            @Value("${ecoembes.plants.cont-socket.port}") int contSocketPort,
            @Value("${ecoembes.plants.timeout-ms}") long timeoutMs) {

        this.plasSbBaseUrl = plasSbBaseUrl;
        this.contSocketHost = contSocketHost;
        this.contSocketPort = contSocketPort;
        this.timeoutMs = timeoutMs;
    }

    public IPlantGateway createPlant(String plantId) {
        if ("PL-01".equals(plantId)) {
            return new PlasSbGateway(
                    URI.create(plasSbBaseUrl),
                    Duration.ofMillis(timeoutMs)
            );
        }

        if ("PL-02".equals(plantId)) {
            return new ContSocketGateway(
                    contSocketHost,
                    contSocketPort,
                    Duration.ofMillis(timeoutMs)
            );
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No existe un adaptador para la planta " + plantId
        );
    }
}
