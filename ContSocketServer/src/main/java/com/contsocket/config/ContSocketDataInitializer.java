package com.contsocket.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.contsocket.service.ContSocketPlantService;

public class ContSocketDataInitializer {
    private final ContSocketPlantService plantService;
    private final BigDecimal dailyCapacity;

    public ContSocketDataInitializer(ContSocketPlantService plantService, BigDecimal dailyCapacity) {
        this.plantService = plantService;
        this.dailyCapacity = dailyCapacity;
    }

    public void refresh() {
        LocalDate today = LocalDate.now();
        for (int i = 0; i <= 10; i++) {
            plantService.addCapacityIfAbsent(today.plusDays(i), dailyCapacity);
        }
    }
}
