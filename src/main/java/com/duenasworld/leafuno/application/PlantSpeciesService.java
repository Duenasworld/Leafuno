package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.application.dto.PlantSpeciesCreateInput;
import com.duenasworld.leafuno.application.dto.PlantSpeciesUpdateDeleteInput;
import com.duenasworld.leafuno.application.validation.PlantSpeciesValidatorService;
import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.SystemException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Initializes, reads and manages the active plant species catalogue.
 *
 * <p>The bundled catalogue is only a seed source. It is copied to the active catalogue
 * repository when no catalogue file exists. Later reads use that repository alone.</p>
 *
 * @implNote Requirement traceability: FA-15, SFA-01, NFA-02, NFA-08.
 */
@Service
public class PlantSpeciesService {

    private final PlantSpeciesDefaultRepository defaultCatalog;
    private final PlantSpeciesRepository activeCatalog;
    private final PlantRepository plantRepository;
    private final PlantSpeciesValidatorService validator;
    private boolean loaded;

    public PlantSpeciesService(PlantSpeciesDefaultRepository defaultCatalog,
                               PlantSpeciesRepository activeCatalog,
                               PlantRepository plantRepository,
                               PlantSpeciesValidatorService validator) {
        this.defaultCatalog = defaultCatalog;
        this.activeCatalog = activeCatalog;
        this.plantRepository = plantRepository;
        this.validator = validator;
    }

    /**
     * Loads the existing active catalogue, or initializes it from the bundled catalogue once.
     * An existing file is never replaced during this operation.
     *
     * @return active species and warnings from both the seed and active catalogue
     * @implNote Requirement traceability: FA-15, SFA-01, NFA-02.
     */
    public synchronized LoadResult<PlantSpecies> load() {
        if (!loaded) {
            activeCatalog.loadOrInitialize(defaultCatalog.findAllSpecies());
            loaded = true;
        }
        return new LoadResult<>(ResultOrdering.species(activeCatalog.findAllSpecies()), getWarningsWithoutLoading());
    }

    /**
     * Returns an immutable snapshot of the active catalogue.
     *
     * @implNote Requirement traceability: FA-04, SFA-01.
     */
    public List<PlantSpecies> getAllSpecies() {
        return load().items();
    }

    /**
     * Finds a species only in the active catalogue.
     *
     * @implNote Requirement traceability: FA-04, FA-09, SFA-01.
     */
    public Optional<PlantSpecies> findSpeciesById(String id) {
        return activeCatalog.findSpeciesById(id);
    }

    /**
     * Returns seed and active-catalogue warnings after ensuring the catalogue is loaded.
     */
    public List<ApplicationWarning> getWarnings() {
        return getWarningsWithoutLoading();
    }

    private List<ApplicationWarning> getWarningsWithoutLoading() {
        List<ApplicationWarning> warnings = new ArrayList<>(defaultCatalog.getWarnings());
        warnings.addAll(activeCatalog.getWarnings());
        return List.copyOf(warnings);
    }

    /**
     * Validates and persists a new species with a generated stable ID.
     * @implNote Requirement traceability: SFA-01, NFA-02, NFA-08.
     */
    public PlantSpecies createPlantSpecies(PlantSpeciesCreateInput input) {
        load();
        validator.validateCreatePlantSpecies(input);

        PlantSpecies species = PlantSpecies.createNew(
                input.name(),
                input.botanicalName(),
                input.synonyms(),
                input.family(),
                input.lightLevel(),
                input.temperatureLevel(),
                input.humidityLevel(),
                input.baseIntervalDays(),
                input.idealLocationDetail(),
                input.preferredTemperatureRange(),
                input.wateringIntervalPractice(),
                input.wateringCheckAlternative(),
                input.description(),
                input.careNote(),
                input.userName(),
                input.sources()
        );
        activeCatalog.addPlantSpecies(species);
        return species;
    }

    /**
     * Updates an entry while retaining its ID and creation metadata.
     * @implNote Requirement traceability: SFA-01, NFA-02, NFA-08.
     */
    public PlantSpecies updatePlantSpecies(PlantSpeciesUpdateDeleteInput input) {
        load();
        validator.validateUpdatePlantSpecies(input);

        PlantSpecies existing = findSpeciesById(input.plantSpeciesId())
                .orElseThrow(() -> new NotFoundException(UserCode.PLANT_SPECIES_NOT_FOUND));

        PlantSpecies updated = new PlantSpecies();
        updated.setSpeciesId(existing.getSpeciesId());
        updated.setName(input.name());
        updated.setBotanicalName(input.botanicalName());
        updated.setSynonyms(input.synonyms());
        updated.setFamily(input.family());
        updated.setLightLevel(input.lightLevel());
        updated.setTemperatureLevel(input.temperatureLevel());
        updated.setHumidityLevel(input.humidityLevel());
        updated.setBaseIntervalDays(input.baseIntervalDays());
        updated.setIdealLocationDetail(input.idealLocationDetail());
        updated.setPreferredTemperatureRange(input.preferredTemperatureRange());
        updated.setWateringIntervalPractice(input.wateringIntervalPractice());
        updated.setWateringCheckAlternative(input.wateringCheckAlternative());
        updated.setDescription(input.description());
        updated.setCareNote(input.careNote());
        updated.setUpdatedBy(input.userName());
        updated.setUpdateDateTime(LocalDateTime.now());
        updated.setCreatedBy(existing.getCreatedBy());
        updated.setCreationDateTime(existing.getCreationDateTime());
        updated.setSources(input.sources());

        activeCatalog.updatePlantSpecies(updated);
        return updated;
    }

    /**
     * Deletes a species only when no plant references its ID.
     *
     * @throws NotFoundException if the species ID is absent from the active catalogue
     * @throws ConflictException if plants still refer to the species
     * @implNote Requirement traceability: SFA-01, NFA-02, NFA-08.
     */
    public void deletePlantSpecies(PlantSpeciesUpdateDeleteInput input) {
        load();
        validator.validateDeletePlantSpecies(input);

        PlantSpecies species = findSpeciesById(input.plantSpeciesId())
                .orElseThrow(() -> new NotFoundException(UserCode.PLANT_SPECIES_NOT_FOUND));
        List<String> plantsUsingSpecies = plantRepository.findAllPlants().stream()
                .filter(plant -> species.getSpeciesId().equals(plant.getPlantSpeciesId()))
                .map(Plant::getPersonalName)
                .toList();

        if (!plantsUsingSpecies.isEmpty()) {
            throw new ConflictException(UserCode.PLANT_SPECIES_HAS_STILL_PLANTS, plantsUsingSpecies);
        }
        activeCatalog.deletePlantSpecies(species);
    }

    /**
     * Explicitly restores the active catalogue from the bundled seed.
     * Any existing plants prevent the reset, including those using default species.
     *
     * @throws ConflictException if plants still exist
     * @throws SystemException if the bundled catalogue has no usable entries
     * @implNote Requirement traceability: NFA-02. Reset is an agreed extension without a dedicated
     * requirement ID in the current specification.
     */
    public void resetToDefaultCatalog() {
        load();
        List<PlantSpecies> defaults = defaultCatalog.findAllSpecies();
        if (defaults.isEmpty()) {
            throw new SystemException(UserCode.CATALOG_STRUCTURE_INVALID);
        }

        List<String> plantsUsingCatalog = plantRepository.findAllPlants().stream()
                .map(Plant::getPersonalName)
                .toList();
        if (!plantsUsingCatalog.isEmpty()) {
            throw new ConflictException(UserCode.PLANT_SPECIES_HAS_STILL_PLANTS, plantsUsingCatalog);
        }

        activeCatalog.replaceAllSpecies(defaults);
    }
}
