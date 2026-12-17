package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.application.validation.PlantValidatorService;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates plant use cases by delegating request validation, looking up current
 * plant records, creating or updating domain plants, and delegating persistence.
 *
 * <p>Input rules belong to {@link PlantValidatorService}. This service decides
 * the use-case order and reports missing plants with typed exceptions. The
 * repository owns in-memory storage, duplicate checks, and JSON persistence.</p>
 *
 * @implNote Requirement traceability: FA-04, FA-05, FA-06, FA-11, FA-19, NFA-07, NFA-08.
 */
@Service
public class PlantService {

    private final PlantRepository plantRepository;
    private final PlantValidatorService plantValidator;
    private final Clock clock;

    /**
     * Creates the plant use-case coordinator.
     *
     * @param plantRepository reads and persists plants
     * @param plantValidator checks plant request values and referenced species/location IDs
     * @param clock supplies the current date when a new plant needs a default watering date
     */
    public PlantService(PlantRepository plantRepository, PlantValidatorService plantValidator, Clock clock) {
        this.plantRepository = plantRepository;
        this.plantValidator = plantValidator;
        this.clock = clock;
    }

    /**
     * Returns an immutable snapshot of the plants currently held by the repository.
     * This does not reread the JSON file.
     *
     * @return current plant snapshot
     * @implNote Requirement traceability: FA-07, NFA-08.
     */
    public List<Plant> getAllPlants() {
        return ResultOrdering.plants(plantRepository.findAllPlants());
    }

    /**
     * Looks up a plant in the repository's current in-memory state.
     *
     * @param id plant ID to find
     * @return the plant if present, otherwise {@link Optional#empty()}
     * @implNote Requirement traceability: FA-05, FA-06, FA-11, NFA-08.
     */
    public Optional<Plant> findPlantById(String id) {
        return plantRepository.findPlantById(id);
    }

    /**
     * Validates the request, creates a domain plant, and persists it.
     * A missing last-watered date is defaulted by {@link Plant#createNew} using
     * the injected clock. A normal return means persistence succeeded.
     *
     * @param input submitted plant values
     * @return the newly created plant
     * @throws com.duenasworld.leafuno.domain.errorHandling.ValidationException if a validator rule rejects the request
     * @throws com.duenasworld.leafuno.domain.errorHandling.ConflictException if the plant key already exists
     * @throws com.duenasworld.leafuno.domain.errorHandling.StorageException if persistence fails
     *
     * @implNote Requirement traceability: FA-04, FA-16, FA-19.
     */
    public Plant createPlant(PlantCreateInput input) {
        plantValidator.validateCreatePlant(input);

        Plant plant = Plant.createNew(
                input.personalName(),
                input.plantSpeciesId(),
                input.locationId(),
                input.lastWateredDate(),
                input.plantNotes(),
                input.createdBy(),
                clock
        );
        plantRepository.addPlant(plant);
        return plant;
    }

    /**
     * Validates the update request, looks up the plant by ID, and delegates the update.
     * Validation currently happens before the plant lookup. The repository retains
     * creation metadata and returns the persisted replacement.
     *
     * @param input plant ID and proposed replacement values
     * @return updated plant after persistence succeeds
     * @throws com.duenasworld.leafuno.domain.errorHandling.ValidationException if a validator rule rejects the request
     * @throws NotFoundException if the plant ID is not present
     * @throws com.duenasworld.leafuno.domain.errorHandling.ConflictException if another plant has the same key
     * @throws com.duenasworld.leafuno.domain.errorHandling.StorageException if persistence fails
     *
     * @implNote Requirement traceability: FA-05, FA-16, FA-19, NFA-08.
     */
    public Plant updatePlant(PlantUpdateDeleteInput input) {
        plantValidator.validateUpdatePlant(input);

        Plant plant = plantRepository.findPlantById(input.plantId())
                .orElseThrow(() ->
                        new NotFoundException(UserCode.PLANT_NOT_FOUND));

        return plantRepository.updatePlant(plant, input);
    }

    /**
     * Validates the delete request, verifies that the plant exists, and deletes it.
     * This use case returns no entity; a normal return means deletion and persistence
     * both succeeded.
     *
     * @param input plant ID and updating-user audit value
     * @throws com.duenasworld.leafuno.domain.errorHandling.ValidationException if the ID or audit value is missing
     * @throws NotFoundException if the plant ID is not present
     * @throws com.duenasworld.leafuno.domain.errorHandling.StorageException if persistence fails
     *
     * @implNote Requirement traceability: FA-06, FA-16, FA-19, NFA-08.
     */
    public void deletePlant(PlantUpdateDeleteInput input) {
        plantValidator.validateDeletePlant(input);

        Plant plant = plantRepository.findPlantById(input.plantId())
                .orElseThrow(() ->
                        new NotFoundException(UserCode.PLANT_NOT_FOUND));

        plantRepository.deletePlant(plant.getId());
    }

    /**
     * Validates and persists a watering confirmation.
     * If the request has no selected date, the repository uses today from its clock;
     * otherwise it stores the supplied date. The plant itself must still exist.
     *
     * @param input plant ID, updating user, and optional actual watering date
     * @return the updated plant after persistence succeeds
     * @throws com.duenasworld.leafuno.domain.errorHandling.ValidationException if request values are invalid
     * @throws NotFoundException if the plant ID is not present
     * @throws com.duenasworld.leafuno.domain.errorHandling.StorageException if persistence fails
     *
     * @implNote Requirement traceability: FA-11, FA-16, FA-19, NFA-08.
     */
    public Plant setNewWateringDate(PlantWateringConfirmationInput input) {
        plantValidator.validatePlantWateringDate(input);

        Plant plant = plantRepository.findPlantById(input.plantId())
                .orElseThrow(() ->
                        new NotFoundException(UserCode.PLANT_NOT_FOUND));

        return plantRepository.updatePlantWateringDate(plant, input);
    }



}
