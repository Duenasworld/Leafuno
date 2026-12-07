package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.*;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.SystemException;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.*;
import com.duenasworld.leafuno.domain.rules.TemperatureAssessment;
import com.duenasworld.leafuno.domain.rules.LightAssessment;
import com.duenasworld.leafuno.infrastructure.persistence.JsonInventoryRepository;
import com.duenasworld.leafuno.infrastructure.persistence.JsonPlantRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates application use cases and access to catalogue and inventory data.
 *
 * @author Patricia Lüthi
 */
@Service
public class InventoryService {

    private final JsonPlantRepository speciesRepository;
    private final InventoryRepository inventoryRepository;
    private final TemperatureAssessment temperatureAssessment = new TemperatureAssessment();
    private final LightAssessment lightAssessment = new LightAssessment();
    private List<UserMessage> userMessages = new ArrayList<>();


    @Value("${app.user.name}")
    private String userName;

    public InventoryService(
            JsonPlantRepository speciesRepository,
            InventoryRepository inventoryRepository
    ) {
        this.speciesRepository = speciesRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public LoadAllDataResult getAllDataAtStart() {
        List<UserMessage> messages = new ArrayList<>(speciesRepository.getMessages());
        messages.addAll(inventoryRepository.loadAll());
        return new LoadAllDataResult(getAllPlantSpecies(), getAllLocations(), getAllPlants(), messages);
    }

    public List<Plant> getAllPlants() {
        return inventoryRepository.findAllPlants();
    }

    public List<PlantSpecies> getAllPlantSpecies() {
        return speciesRepository.findAllSpecies();
    }

    public Optional<PlantSpecies> findPlantSpeciesById(String id) {
        return speciesRepository.findSpeciesById(id);
    }

    public List<Location> getAllLocations() {
        return inventoryRepository.findAllLocations();
    }

    public Optional<Location> findLocationById(String id) {
        return inventoryRepository.findLocationById(id);
    }


    public Optional<Plant> findPlantById(String id) {
        return inventoryRepository.findPlantById(id);
    }

    public LocationCreateResult createLocation(LocationCreateInput input) {
        Location location = Location.createNew(
                input.roomName(),
                input.spotName(),
                input.lightLevel(),
                input.temperatureLevel(),
                this.userName
        );
        userMessages = inventoryRepository.addLocation(location);
        return new LocationCreateResult(location,  userMessages);
    }


    public List<UserMessage> getCatalogLoadMessages() {
        return speciesRepository.getMessages();
    }


    public PlantCreateResult createPlant(PlantCreateInput input){
        Plant plant = Plant.createNew(
                input.personalName(),
                input.plantSpeciesId(),
                input.locationId(),
                input.lastWateredDate(),
                input.ownNotes(),
                this.userName
        );
        userMessages = inventoryRepository.addPlant(plant);

        return new PlantCreateResult(plant, userMessages);
    }

    /** get the general information about the required temperature the plant would need */
    public TemperatureLevel getTemperatureRequirementForPlant(String plantId) {
        Plant plant = getPlantDetail(plantId);
        Optional<PlantSpecies> species = getPlantSpeciesDetail(plant);
        PlantSpecies foundSpecies = species.orElseThrow(
                () -> new SystemException(UserCode.PLANT_SPECIES_NOT_FOUND)
        );
         return foundSpecies.getTemperatureRequirement();
    }

    /** get the temperature assessment based on location and plant species basic information */
    public AssessmentResult getTemperatureAssessmentForPlant(String plantId) {
        Plant plant = getPlantDetail(plantId);

        Optional<Location> location = getLocationDetail(plant);
        Optional<PlantSpecies> species = getPlantSpeciesDetail(plant);

        if (location.isPresent() && species.isPresent()) {      /* location and plant species info available */
            Location foundLocation = location.get();
            PlantSpecies foundSpecies = species.get();
            return temperatureAssessment.assess(foundSpecies.getTemperatureRequirement(),
                    foundLocation.getTemperatureLevel());
        }
        else if (species.isPresent()) {                         /* only plant species info available */
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.PLANT_LOCATION_NOT_FOUND
            );
        } else {                                                /* only location info available */
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.PLANT_SPECIES_NOT_FOUND
            );
        }
    }

    /** get the general information about the required light the plant would need */
    public LightLevel getLightRequirementForPlant(String plantId) {
        Plant plant = getPlantDetail(plantId);
        Optional<PlantSpecies> species = getPlantSpeciesDetail(plant);
        PlantSpecies foundSpecies = species.orElseThrow(
                () -> new SystemException(UserCode.PLANT_SPECIES_NOT_FOUND)
        );
        return foundSpecies.getLightRequirement();
    }

    /** get the light assessment based on location and plant species basic information */
    public AssessmentResult getLightAssessmentForPlant(String plantId) {
        Plant plant = getPlantDetail(plantId);

        Optional<Location> location = getLocationDetail(plant);
        Optional<PlantSpecies> species = getPlantSpeciesDetail(plant);

        if (location.isPresent() && species.isPresent()) {      /* location and plant species info available */
            Location foundLocation = location.get();
            PlantSpecies foundSpecies = species.get();
            return lightAssessment.assess(foundSpecies.getLightRequirement(), foundLocation.getLightLevel());
        }
        else if (species.isPresent()) {                         /* only plant species info available */
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.PLANT_LOCATION_NOT_FOUND
            );
        } else {                                                /* only location info available */
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.PLANT_SPECIES_NOT_FOUND
            );
        }
    }

    /** get information about the plant in question */
    private Plant getPlantDetail(String plantId) {
        return inventoryRepository.findPlantById(plantId)
                .orElseThrow(() -> new SystemException(UserCode.PLANT_NOT_FOUND));
    }

    /** get location information if available */
    private Optional<Location> getLocationDetail(Plant plant) {
        return inventoryRepository.findLocationById(plant.getLocationId());
    }

    /** get plant species information if available */
    private Optional<PlantSpecies> getPlantSpeciesDetail(Plant plant) {
        return speciesRepository.findSpeciesById(plant.getPlantSpeciesId());

    }



}

