package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates the plant use cases that are currently implemented.
 *
 * @implNote Requirement traceability: FA-04, FA-05, FA-06, FA-11, FA-19, NFA-07, NFA-08.
 */
@Service
public class PlantService {

    private final PlantRepository plantRepository;
    private final PlantValidatorService plantValidator;
    private final Clock clock;

    public PlantService(PlantRepository plantRepository, PlantValidatorService plantValidator, Clock clock) {
        this.plantRepository = plantRepository;
        this.plantValidator = plantValidator;
    this.clock = clock;
    }

    /**
     * Returns the plants currently held by the repository.
     *
     * @implNote Requirement traceability: FA-07, NFA-08.
     */
    public List<Plant> getAllPlants() {
        return plantRepository.findAllPlants();
    }

    /**
     * Finds a plant by its identifier.
     *
     * @implNote Requirement traceability: FA-05, FA-06, FA-11, NFA-08.
     */
    public Optional<Plant> findPlantById(String id) {
        return plantRepository.findPlantById(id);
    }

    /**
     * Creates a plant, persists it, and returns any storage messages.
     *
     * @implNote Requirement traceability: FA-04, FA-16, FA-19.
     */
    public CRUDResult<Plant> createPlant(PlantCreateInput input) {
        List<UserMessage> validationMessages = plantValidator.validateCreatePlant(input);
        if (!validationMessages.isEmpty()) {
            return new CRUDResult<>(null, validationMessages);
        }
        Plant plant = Plant.createNew(
                input.personalName(),
                input.plantSpeciesId(),
                input.locationId(),
                input.lastWateredDate(),
                input.plantNotes(),
                input.createdBy(),
                clock
        );
        validationMessages = plantRepository.addPlant(plant);
        // when ok return new plant, else return null as object
        return new CRUDResult<>(validationMessages.isEmpty() ? plant : null, validationMessages);
    }

    /**
     * Updates the given plant with the supplied values.
     *
     * @implNote Requirement traceability: FA-05, FA-16, FA-19, NFA-08.
     */
    public CRUDResult<Plant> updatePlant(PlantUpdateDeleteInput input) {
        Optional<Plant> plant = findPlantById(input.plantId());
        // given plant is not found
        if (plant.isEmpty()) {
            return plantNotFoundResult(
                    OccuredAt.PLANT_UPDATE_PROCESS,
                    input.updatedBy(),
                    "PlantName: " + input.personalName()
            );
        }

        List<UserMessage> validationMessages = plantValidator.validateUpdatePlant(input);
        if (!validationMessages.isEmpty()) {
            return new CRUDResult<>(null, validationMessages);
        }

        return plantRepository.updatePlant(plant.get(), input);
    }

    /**
     * Deletes an existing plant through the repository port.
     *
     * @implNote Requirement traceability: FA-06, FA-16, FA-19, NFA-08.
     */
    public CRUDResult<Plant> deletePlant(PlantUpdateDeleteInput input) {

        Optional<Plant> plant = findPlantById(input.plantId());

        // given plant is not found
        if (plant.isEmpty()) {
            return plantNotFoundResult(
                    OccuredAt.PLANT_DELETE_PROCESS,
                    input.updatedBy(),
                    "Plant ID: " + input.plantId()
            );
        }
        return plantRepository.deletePlant(plant.get(), input.updatedBy());
    }

    /**
     * Records a watering confirmation, optionally using a user-selected past date.
     *
     * @implNote Requirement traceability: FA-11, FA-16, FA-19, NFA-08.
     */
    public CRUDResult<Plant> setNewWateringDate(PlantWateringConfirmationInput input) {

        Optional<Plant> plant = findPlantById(input.plantId());

        // given plant is not found
        if (plant.isEmpty()) {
            return plantNotFoundResult(
                    OccuredAt.WATERING_STATE_UPDATE,
                    input.updatedBy(),
                    "Plant ID: " + input.plantId()
            );
        }

        return plantRepository.updatePlantWateringDate(plant.get(), input);
    }

    /**
     * Builds a coded result when the requested plant does not exist.
     *
     * @implNote Requirement traceability: FA-19.
     */
    private CRUDResult<Plant> plantNotFoundResult(
            OccuredAt occuredAt,
            String updatedBy,
            String details
    ) {
        UserMessage message = new UserMessage(
                UserMessage.Type.ERROR,
                UserCode.PLANT_NOT_FOUND,
                occuredAt,
                updatedBy,
                details
        );

        return new CRUDResult<>(null, List.of(message));
    }

}
