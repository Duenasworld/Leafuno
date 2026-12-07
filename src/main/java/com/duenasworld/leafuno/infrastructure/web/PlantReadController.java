package com.duenasworld.leafuno.infrastructure.web;

import com.duenasworld.leafuno.application.InventoryService;
import com.duenasworld.leafuno.application.dto.*;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes HTTP endpoints for reading and manually checking shared inventory operations.
 *
 * @author Patricia Lüthi
 */
@RestController
public class PlantReadController {
    private List<Plant> plants;
    private List<Location> locations;

    private final InventoryService inventoryService;

    public PlantReadController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/")
    public LoadAllDataResult getAllData() {
        return inventoryService.loadAllDataAtStart();
    }


    /** Returns the current locations for the read-only web view and API checks. */
    @GetMapping("/location")
    public List<Location> getLocations() {
        return inventoryService.getAllLocations();
    }

    @PostMapping("/location")
    public LocationCreateResult addLocation(@RequestBody LocationCreateInput input) {
        return inventoryService.createLocation(input);
    }

    @GetMapping("/plant")
    public List<Plant> getPlants() {
        return inventoryService.getAllPlants();
    }

    @PostMapping("/plant")
    public PlantCreateResult addPlant(@RequestBody PlantCreateInput input) {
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

    /** Returns messages collected while the species catalogue was loaded. */
    @GetMapping("/catalog/messages")
    public List<UserMessage> getCatalogMessages() {
        return inventoryService.getCatalogLoadMessages();
    }
    /* end testing */


}
