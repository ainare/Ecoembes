package com.plassb.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.plassb.dao.IPlantCapacityRepository;
import com.plassb.domain.PlantCapacityDay;

@Component
public class PlasSbDataInitializer implements CommandLineRunner {
    private final IPlantCapacityRepository plantCapacityRepository;
    private final BigDecimal dailyCapacity;

    public PlasSbDataInitializer(IPlantCapacityRepository plantCapacityRepository,
            @Value("${plassb.daily-capacity-tons}") BigDecimal dailyCapacity) {
        this.plantCapacityRepository = plantCapacityRepository;
        this.dailyCapacity = dailyCapacity;
    }

    @Override
    @Transactional
    public void run(String... args) {
        refresh();
    }

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void refresh() {
        LocalDate today = LocalDate.now();
        for (int i = 0; i <= 10; i++) {
            LocalDate date = today.plusDays(i);
            if (!plantCapacityRepository.existsById(date)) {
                plantCapacityRepository.save(new PlantCapacityDay(date, dailyCapacity));
            }
        }
    }
}
