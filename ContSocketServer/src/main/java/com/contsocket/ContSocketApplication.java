package com.contsocket;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.contsocket.config.ContSocketDataInitializer;
import com.contsocket.service.ContSocketPlantService;
import com.contsocket.socket.ContSocketTcpServer;

public class ContSocketApplication {
    public static void main(String[] args) throws IOException {
        Properties properties = new Properties();
        try (InputStream input = ContSocketApplication.class.getResourceAsStream("/contsocket.properties")) {
            if (input == null) throw new IOException("Missing contsocket.properties");
            properties.load(input);
        }
        int port = Integer.parseInt(args.length > 0 ? args[0] : properties.getProperty("server.port"));
        int timeout = Integer.parseInt(properties.getProperty("server.timeout-ms"));
        BigDecimal dailyCapacity = new BigDecimal(properties.getProperty("plant.daily-capacity-tons"));

        ContSocketPlantService plantService = new ContSocketPlantService();
        ContSocketDataInitializer initializer = new ContSocketDataInitializer(plantService, dailyCapacity);
        initializer.refresh();

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(initializer::refresh, 1, 1, TimeUnit.MINUTES);
        try {
            new ContSocketTcpServer(port, timeout, plantService).start();
        } finally {
            scheduler.shutdownNow();
        }
    }
}
