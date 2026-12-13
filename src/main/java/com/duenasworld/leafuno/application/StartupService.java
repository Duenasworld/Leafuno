package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Loads startup data in dependency order and combines all non-fatal loading messages.
 * @implNote Requirement traceability: FA-15, FA-19, NFA-02.
 */
@Service
public class StartupService {

    private final PlantSpeciesService catalog;
    private final LocationRepository locationRepository;
    private final PlantRepository plantRepository;

    public StartupService(PlantSpeciesService catalog, LocationRepository locationRepository,
                          PlantRepository plantRepository) {
        this.catalog = catalog;
        this.locationRepository = locationRepository;
        this.plantRepository = plantRepository;
    }

    /** Loads species, locations, and plants before the UI consumes the result.
     * @implNote Requirement traceability: FA-15, FA-19, NFA-02.
     */
    public LoadAllDataResult loadAllDataAtStart() {
        List<UserMessage> messages = new ArrayList<>(catalog.getMessages());
        messages.addAll(locationRepository.load());   // locations first: plants refer to them
        messages.addAll(plantRepository.load());
        return new LoadAllDataResult(catalog.getAllSpecies(), locationRepository.findAllLocations(),
                plantRepository.findAllPlants(), messages);
    }
}
