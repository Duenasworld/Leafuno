package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Loads startup data in dependency order and combines recoverable loading warnings.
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
        var locationLoad = locationRepository.load();
        var plantLoad = plantRepository.load();
        List<ApplicationWarning> warnings = new ArrayList<>(catalog.getWarnings());
        warnings.addAll(locationLoad.warnings());
        warnings.addAll(plantLoad.warnings());
        return new LoadAllDataResult(catalog.getAllSpecies(), locationRepository.findAllLocations(),
                plantRepository.findAllPlants(), warnings);
    }
}
