package com.ecoembes.client.config;

import java.time.Duration;

public class ClientConfig {
    public static final String BASE_URL = System.getProperty("ecoembes.api.url", "http://localhost:8080");
    public static final Duration REQUEST_TIMEOUT = Duration.ofMillis(
            Long.parseLong(System.getProperty("ecoembes.api.timeoutMs", "3000"))
    );
}