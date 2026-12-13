package com.duenasworld.leafuno.infrastructure.web;

import com.duenasworld.leafuno.application.PlantAssesssmentService;
import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.PlantService;
import com.duenasworld.leafuno.application.PlantSpeciesService;
import com.duenasworld.leafuno.application.StartupService;
import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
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

    private final PlantService plantService;
    private final LocationService locationService;
    private final PlantSpeciesService plantSpeciesService;
    private final PlantAssesssmentService plantAssesssmentService;
    private final StartupService startupService;

    public PlantReadController(PlantService plantService,
                               LocationService locationService,
                               PlantSpeciesService plantSpeciesService,
                               PlantAssesssmentService plantAssesssmentService,
                               StartupService startupService) {
        this.plantService = plantService;
        this.locationService = locationService;
        this.plantSpeciesService = plantSpeciesService;
        this.plantAssesssmentService = plantAssesssmentService;
        this.startupService = startupService;
    }

    /** Returns the startup data (catalogue, locations, plants and loading messages) as JSON. */
    @GetMapping("/")
    public LoadAllDataResult status() {
        return startupService.loadAllDataAtStart();
    }


    /** Returns the current locations for the read-only web view and API checks. */
    @GetMapping("/location")
    public List<Location> getLocations() {
        return locationService.getAllLocations();
    }

    @PostMapping("/location")
    public CRUDResult<Location> addLocation(@RequestBody LocationCreateInput input) {
        return locationService.createLocation(input);
    }

    @GetMapping("/plant")
    public List<Plant> getPlants() {
        return plantService.getAllPlants();
    }

    @PostMapping("/plant")
    public CRUDResult<Plant> addPlant(@RequestBody PlantCreateInput input) {
        return plantService.createPlant(input);
    }

    @GetMapping("/plant/temperature-requirement/{id}")
    public String getTemperatureRequirement(@PathVariable String id) {
        return plantAssesssmentService.getTemperatureRequirementForPlant(id).name();
    }
    @GetMapping("/plant/assess-temperature-requirement/{id}")
    public AssessmentResult getTemperatureAssessment(@PathVariable String id) {
        return plantAssesssmentService.getTemperatureAssessmentForPlant(id);
    }

    @GetMapping("/plant/light-requirement/{id}")
    public String getLightRequirement(@PathVariable String id) {
        return plantAssesssmentService.getLightRequirementForPlant(id).name();
    }
    @GetMapping("/plant/assess-light-requirement/{id}")
    public AssessmentResult getLightAssessment(@PathVariable String id) {
        return plantAssesssmentService.getLightAssessmentForPlant(id);
    }

    /** Returns messages collected while the species catalogue was loaded. */
    @GetMapping("/catalog/messages")
    public List<UserMessage> getCatalogMessages() {
        return plantSpeciesService.getMessages();
    }
    /* end testing */


}
