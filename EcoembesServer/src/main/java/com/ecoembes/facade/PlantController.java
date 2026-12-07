package com.ecoembes.facade;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ecoembes.dto.PlantCapacityDTO;
import com.ecoembes.dto.PlantDTO;
import com.ecoembes.service.PlantAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.ecoembes.domain.PlantCapacity;

@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Plants", description = "Operaciones relacionadas con las plantas de reciclaje")
@RestController
@RequestMapping("/plants")
public class PlantController {

    private final PlantAppService plantAppService;

    public PlantController(PlantAppService plantAppService) {
        this.plantAppService = plantAppService;
    }

    @Operation(summary = "List recycling plants")
    @ApiResponse(responseCode = "200", description = "Plant catalog")
    @ApiResponse(responseCode = "401", description = "Invalid or missing token")
    @GetMapping
    public ResponseEntity<List<PlantDTO>> getAllPlants() {
        return ResponseEntity.ok(plantAppService.getAllPlants().stream()
                .map(plant -> new PlantDTO(plant.getId(), plant.getName())).toList());
    }

    @Operation(
            summary = "Consultar capacidad de una planta",
            description = "Devuelve la capacidad disponible de una planta para una fecha determinada."
    )
    @ApiResponse(responseCode = "200", description = "Capacidad consultada correctamente")
    @ApiResponse(responseCode = "400", description = "Fecha o parámetros incorrectos")
    @ApiResponse(responseCode = "401", description = "Empleado no autenticado")
    @ApiResponse(responseCode = "404", description = "Planta o capacidad no encontrada")
    @ApiResponse(responseCode = "503", description = "External plant unavailable")
    @GetMapping("/{id}/capacity")
    public ResponseEntity<PlantCapacityDTO> getCapacity(
            @PathVariable("id") String id,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    	PlantCapacity capacity = plantAppService.getCapacity(id, date);

    	return ResponseEntity.ok(new PlantCapacityDTO(id.trim(), capacity.date(),
    	                capacity.availableCapacityTons().doubleValue()
    	        )
    	);
    }
}
