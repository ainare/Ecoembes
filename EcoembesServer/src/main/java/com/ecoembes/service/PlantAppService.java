package com.ecoembes.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ecoembes.dao.IPlantRepository;
import com.ecoembes.domain.Plant;
import com.ecoembes.domain.PlantCapacity;
import com.ecoembes.external.IPlantGateway;
import com.ecoembes.external.PlantGatewayFactory;

@Service
public class PlantAppService {
    private final IPlantRepository plantRepository;
    private final PlantGatewayFactory gatewayFactory;

    public PlantAppService(IPlantRepository plantRepository, PlantGatewayFactory gatewayFactory) {
        this.plantRepository = plantRepository;
        this.gatewayFactory = gatewayFactory;
    }

    public List<Plant> getAllPlants() {
        return plantRepository.findAll().stream()
                .sorted(Comparator.comparing(Plant::getId)).toList();
    }

    public Plant findPlant(String plantId) {
        if (plantId == null || plantId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Plant ID is required");
        }
        return plantRepository.findById(plantId.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plant not found"));
    }

    public PlantCapacity getCapacity(String plantId, LocalDate date) {
        if (date == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Date is required");
        }
        Plant plant = findPlant(plantId);
        IPlantGateway gateway = gatewayFactory.createPlant(plant.getId());
        return gateway.checkCapacity(date);
    }
}
