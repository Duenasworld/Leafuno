package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates the plant use cases that are currently implemented.
 */
@Service
public class PlantService {

    private final PlantRepository plantRepository;

    public PlantService(PlantRepository plantRepository) {
        this.plantRepository = plantRepository;
    }

    /**  Returns the plants currently held by the repository.     */
    public List<Plant> getAllPlants() {
        return plantRepository.findAllPlants();
    }

    /** Finds a plant by its identifier.  */
    public Optional<Plant> findPlantById(String id) {
        return plantRepository.findPlantById(id);
    }

    /** Creates a plant, persists it, and returns any storage messages. */
    public CRUDResult<Plant> createPlant(PlantCreateInput input) {
        Plant plant = Plant.createNew(
                input.personalName(),
                input.plantSpeciesId(),
                input.locationId(),
                input.lastWateredDate(),
                input.plantNotes(),
                input.createdBy()
        );
        List<UserMessage> userMessages = plantRepository.addPlant(plant);
        // when ok return new plant, else return null as object
        return new CRUDResult<>(userMessages.isEmpty() ? plant : null, userMessages);
    }

    /** update the given plant with all or partial new values */
    public CRUDResult<Plant> updatePlant(PlantUpdateDeleteInput input) {
        Optional<Plant> plant = findPlantById(input.plantId());

        // given plant is not found
        if (plant.isEmpty()) {
            return plantNotFoundResult(
                    OccuredAt.PLANT_UPDATE_PROCESS,
                    input.updatedBy(),
                    "Plant ID: " + input.plantId()
            );
        }

        return plantRepository.updatePlant(plant.get(), input);
    }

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
     * Looks up a plant or throws a coded exception if it does not exist.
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
