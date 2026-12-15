package com.duenasworld.leafuno.application;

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
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Coordinates create, update, delete, and reset use cases for the active species catalogue.
 * Request validation belongs to {@link PlantSpeciesValidatorService}; the active repository
 * owns duplicate detection and JSON persistence. This service checks plant references before deletion.
 * @implNote Requirement traceability: SFA-01, NFA-02, NFA-08. The explicit reset operation is an
 * agreed extension and has no separate requirement ID in the current specification.
 */
@Service
public class PlantSpeciesManagementService {

    private final PlantSpeciesService catalog;
    private final PlantSpeciesDefaultRepository defaultCatalog;
    private final PlantSpeciesRepository activeCatalog;
    private final PlantRepository plantRepository;
    private final PlantSpeciesValidatorService validator;

    public PlantSpeciesManagementService(
            PlantSpeciesService catalog,
            PlantSpeciesDefaultRepository defaultCatalog,
            PlantSpeciesRepository activeCatalog,
            PlantRepository plantRepository,
            PlantSpeciesValidatorService validator
    ) {
        this.catalog = catalog;
        this.defaultCatalog = defaultCatalog;
        this.activeCatalog = activeCatalog;
        this.plantRepository = plantRepository;
        this.validator = validator;
    }

    /**
     * Validates and persists a new species with a generated stable ID.
     * @implNote Requirement traceability: SFA-01, NFA-02, NFA-08.
     */
    public PlantSpecies createPlantSpecies(PlantSpeciesCreateInput input) {
        catalog.load();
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
        catalog.load();
        validator.validateUpdatePlantSpecies(input);

        PlantSpecies existing = catalog.findSpeciesById(input.plantSpeciesId())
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
        catalog.load();
        validator.validateDeletePlantSpecies(input);

        PlantSpecies species = catalog.findSpeciesById(input.plantSpeciesId())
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
     * Custom species that are still referenced by plants prevent the reset.
     * Existing IDs from the seed are retained so plant references to bundled species remain valid.
     *
     * @throws ConflictException if a plant refers to a custom species that reset would remove
     * @throws SystemException if the bundled catalogue has no usable entries
     * @implNote Requirement traceability: NFA-02. Reset is an agreed extension without a dedicated
     * requirement ID in the current specification.
     */
    public void resetToDefaultCatalog() {
        catalog.load();
        List<PlantSpecies> defaults = defaultCatalog.findAllSpecies();
        if (defaults.isEmpty()) {
            throw new SystemException(UserCode.CATALOG_STRUCTURE_INVALID);
        }

        Set<String> defaultIds = defaults.stream()
                .map(PlantSpecies::getSpeciesId)
                .collect(Collectors.toSet());
        List<String> plantsUsingRemovedSpecies = plantRepository.findAllPlants().stream()
                .filter(plant -> !defaultIds.contains(plant.getPlantSpeciesId()))
                .map(Plant::getPersonalName)
                .toList();
        if (!plantsUsingRemovedSpecies.isEmpty()) {
            throw new ConflictException(UserCode.PLANT_SPECIES_HAS_STILL_PLANTS,
                    plantsUsingRemovedSpecies);
        }

        activeCatalog.replaceAllSpecies(defaults);
    }
}
