package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantCRUDResult;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Coordinates the plant use cases that are currently implemented. */
@Service
public class PlantService {

    private final PlantRepository plantRepository;

    public PlantService(PlantRepository plantRepository) {
        this.plantRepository = plantRepository;
    }

    /** Returns the plants currently held by the repository. */
    public List<Plant> getAllPlants() {
        return plantRepository.findAllPlants();
    }

    /** Finds a plant by its identifier. */
    public Optional<Plant> findPlantById(String id) {
        return plantRepository.findPlantById(id);
    }

    /** Creates a plant, persists it, and returns any storage messages. */
    public PlantCRUDResult createPlant(PlantCreateInput input) {
        Plant plant = Plant.createNew(
                input.personalName(),
                input.plantSpeciesId(),
                input.locationId(),
                input.lastWateredDate(),
                input.plantNotes(),
                input.createdBy()
        );
        List<UserMessage> userMessages = plantRepository.addPlant(plant);

        return new PlantCRUDResult(plant, userMessages);
    }
}
