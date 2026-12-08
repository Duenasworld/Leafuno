package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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
        Optional<Plant> plant = findPlantById(input.id());

        if (plant.isEmpty()) {
            List<UserMessage> userMessages = new ArrayList<>();
            userMessages.add(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.PLANT_NOT_FOUND,
                    OccuredAt.PLANT_UPDATE_PROCESS,
                    input.updatedBy(),
                    "Name: " + input.personalName() + " - Species: " + input.plantSpeciesId() + " - Location: " + input.locationId()
            ));
            return new CRUDResult<>(null, userMessages);
        }

        return plantRepository.updatePlant(plant.get(), input);
    }

    public CRUDResult<Plant> deletePlant(PlantUpdateDeleteInput input) {

        Optional<Plant> plant = findPlantById(input.id());

        // given plant is not found
        if (plant.isEmpty()) {
            List<UserMessage> userMessages = new ArrayList<>();
            userMessages.add(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.PLANT_NOT_FOUND,
                    OccuredAt.PLANT_DELETE_PROCESS,
                    input.updatedBy(),
                    "Name: " + input.personalName() + " - Species: " + input.plantSpeciesId() + " - Location: " + input.locationId()
            ));
            return new CRUDResult<>(null, userMessages);
        }
        return plantRepository.deletePlant(plant.get(), input.updatedBy());
    }

}
