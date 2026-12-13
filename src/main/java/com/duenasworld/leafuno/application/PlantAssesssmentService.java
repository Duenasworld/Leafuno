package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.PlantWateringStateResult;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.SystemException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.*;
import com.duenasworld.leafuno.domain.rules.LightAssessment;
import com.duenasworld.leafuno.domain.rules.TemperatureAssessment;
import com.duenasworld.leafuno.domain.rules.WateringStateAssessment;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Resolves plant, species, and location data before applying domain assessment rules.
 * @implNote Requirement traceability: FA-08, FA-09, FA-10, FA-12, FA-19, NFA-07.
 */
@Service
public class PlantAssesssmentService {

    private final PlantSpeciesService catalog;
    private final LocationRepository locationRepository;
    private final PlantRepository plantRepository;
    private final TemperatureAssessment temperatureAssessment = new TemperatureAssessment();
    private final LightAssessment lightAssessment = new LightAssessment();
    private final WateringStateAssessment wateringStateAssessment;


    /**
     * Creates the coordinator with the data sources required for assessment lookups.
     */
    public PlantAssesssmentService(PlantSpeciesService catalog, LocationRepository locationRepository, PlantRepository plantRepository, Clock clock) {
        this.catalog = catalog;
        this.locationRepository = locationRepository;
        this.plantRepository = plantRepository;
        this.wateringStateAssessment = new WateringStateAssessment(clock);
    }

    /**
     * Returns the species' preferred temperature category for the requested plant.
     * @implNote Requirement traceability: FA-09.
     */
    public TemperatureLevel getTemperatureRequirementForPlant(String plantId) {
        Plant plant = getPlantDetail(plantId);
        Optional<PlantSpecies> species = getPlantSpeciesDetail(plant);
        PlantSpecies foundSpecies = species.orElseThrow(
                () -> new SystemException(UserCode.PLANT_SPECIES_NOT_FOUND)
        );
        return foundSpecies.getTemperatureRequirement();
    }

    /**
     * Assesses the requested plant's temperature requirement against its location.
     * @implNote Requirement traceability: FA-09.
     */
    public AssessmentResult getTemperatureAssessmentForPlant(String plantId) {
        Plant plant = getPlantDetail(plantId);

        Optional<Location> location = getLocationDetail(plant);
        Optional<PlantSpecies> species = getPlantSpeciesDetail(plant);

        if (location.isPresent() && species.isPresent()) {
            Location foundLocation = location.get();
            PlantSpecies foundSpecies = species.get();
            return temperatureAssessment.assess(foundSpecies.getTemperatureRequirement(),
                    foundLocation.getTemperatureLevel());
        } else if (species.isPresent()) {
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.PLANT_LOCATION_NOT_FOUND
            );
        } else {
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.PLANT_SPECIES_NOT_FOUND
            );
        }
    }

    /**
     * Returns the species' preferred light category for the requested plant.
     * @implNote Requirement traceability: FA-08.
     */
    public LightLevel getLightRequirementForPlant(String plantId) {
        Plant plant = getPlantDetail(plantId);
        Optional<PlantSpecies> species = getPlantSpeciesDetail(plant);
        PlantSpecies foundSpecies = species.orElseThrow(
                () -> new SystemException(UserCode.PLANT_SPECIES_NOT_FOUND)
        );
        return foundSpecies.getLightRequirement();
    }

    /**
     * Assesses the requested plant's light requirement against its location.
     * @implNote Requirement traceability: FA-08.
     */
    public AssessmentResult getLightAssessmentForPlant(String plantId) {
        Plant plant = getPlantDetail(plantId);

        Optional<Location> location = getLocationDetail(plant);
        Optional<PlantSpecies> species = getPlantSpeciesDetail(plant);

        if (location.isPresent() && species.isPresent()) {
            Location foundLocation = location.get();
            PlantSpecies foundSpecies = species.get();
            return lightAssessment.assess(foundSpecies.getLightRequirement(), foundLocation.getLightLevel());
        } else if (species.isPresent()) {
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.PLANT_LOCATION_NOT_FOUND
            );
        } else {
            return new AssessmentResult(
                    Suitability.NOT_ASSESSED,
                    AssessmentReason.PLANT_SPECIES_NOT_FOUND
            );
        }
    }

    /**
     * Calculates watering states and reports plants whose species or location data is missing.
     * @implNote Requirement traceability: FA-10, FA-12, FA-19.
     */
    public PlantWateringStateResult getPlantWateringStateForAllPlants() {

        List<UserMessage> messages = new ArrayList<>();
        List<Plant> plants = plantRepository.findAllPlants();
        List<WateringStateResult> calculated = new ArrayList<>();

        for (Plant plant : plants) {
            Optional<Integer> intervalDays = getPlantSpeciesDetail(plant)
                    .map(PlantSpecies::getBaseIntervalDays);

            if (intervalDays.isEmpty()) {
                calculated.add(new WateringStateResult(plant,
                        WateringStateReason.UNKNOWN,
                        null));
                messages.add(new UserMessage(UserMessage.Type.WARNING,
                        UserCode.WATERING_STATE_SPECIES_NOT_FOUND,
                        OccuredAt.WATERING_STATE_CALCULATION,
                        "system",
                        "Plant Name: " + plant.getPersonalName()));
            } else {
                Optional<Location> location = getLocationDetail(plant);
                if (location.isEmpty()) {
                    calculated.add(new WateringStateResult(plant, WateringStateReason.UNKNOWN, null));
                    messages.add(new UserMessage(UserMessage.Type.WARNING,
                            UserCode.WATERING_STATE_LOCATION_NOT_FOUND,
                            OccuredAt.WATERING_STATE_CALCULATION,
                            "system",
                            "Plant Name: " + plant.getPersonalName()));
                    continue;
                }

                Location foundLocation = location.get();
                LightLevel lightLevel = foundLocation.getLightLevel();
                TemperatureLevel temperatureLevel = foundLocation.getTemperatureLevel();
                calculated.add(wateringStateAssessment.assess(
                        plant, intervalDays.get(), lightLevel, temperatureLevel));
            }
        }
        return new PlantWateringStateResult(calculated, messages);
    }

    /**
     * Looks up a plant or throws a coded exception if it does not exist.
     * @implNote Requirement traceability: FA-19.
     */
    private Plant getPlantDetail(String plantId) {
        return plantRepository.findPlantById(plantId)
                .orElseThrow(() -> new SystemException(UserCode.PLANT_NOT_FOUND));
    }

    /**
     * Looks up the location referenced by the plant.
     * @implNote Requirement traceability: FA-08, FA-09.
     */
    private Optional<Location> getLocationDetail(Plant plant) {
        return locationRepository.findLocationById(plant.getLocationId());
    }

    /**
     * Looks up the species referenced by the plant.
     * @implNote Requirement traceability: FA-08, FA-09, FA-10.
     */
    private Optional<PlantSpecies> getPlantSpeciesDetail(Plant plant) {
        return catalog.findSpeciesById(plant.getPlantSpeciesId());
    }
}
