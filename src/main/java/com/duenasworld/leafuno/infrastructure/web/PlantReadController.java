package com.duenasworld.leafuno.infrastructure.web;

import com.duenasworld.leafuno.application.InventoryService;
import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Temporary HTTP endpoints for checking shared inventory operations.
 */
@RestController
public class PlantReadController {

    private final InventoryService inventoryService;

    public PlantReadController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/")
    public String status() {
        return "Leafuno-Server läuft!";
    }


    /** for testing only !!!!!!!!!!!! */
    @GetMapping("/location")
    public List<Location> getLocations() {
        return inventoryService.getAllLocations();
    }

    @PostMapping("/location")
    public Location addLocation(@RequestBody LocationCreateInput input) {
        return inventoryService.createLocation(input);
    }

    @GetMapping("/plant")
    public List<Plant> getPlants() {
        return inventoryService.getAllPlants();
    }

    @PostMapping("/plant")
    public Plant addPlant(@RequestBody PlantCreateInput input) {
        return inventoryService.createPlant(input);
    }

    @GetMapping("/plant/temperature-requirement/{id}")
    public String getTemperatureRequirement(@PathVariable String id) {
        return inventoryService.getTemperatureRequirementForPlant(id).name();
    }
    @GetMapping("/plant/assess-temperature-requirement/{id}")
    public AssessmentResult getTemperatureAssessment(@PathVariable String id) {
        return inventoryService.getTemperatureAssessmentForPlant(id);
    }

    @GetMapping("/plant/light-requirement/{id}")
    public String getLightRequirement(@PathVariable String id) {
        return inventoryService.getLightRequirementForPlant(id).name();
    }
    @GetMapping("/plant/assess-light-requirement/{id}")
    public AssessmentResult getLightAssessment(@PathVariable String id) {
        return inventoryService.getLightAssessmentForPlant(id);
    }

    @GetMapping("/catalog/messages")
    public List<UserMessage> getCatalogMessages() {
        return inventoryService.getCatalogLoadMessages();
    }
    /** end testing */


}
