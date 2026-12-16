package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.PlantSpeciesRepository;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Loads and persists the active, editable species catalogue as {@code species.json}.
 * The bundled catalogue is copied into this file only when the active catalogue file is absent.
 * Existing files are loaded as they are; a damaged file is never silently replaced by defaults.
 * @implNote Requirement traceability: FA-15, SFA-01, NFA-02, NFA-08.
 */
@Repository
public class JsonPlantSpeciesRepository implements PlantSpeciesRepository {

    private final JsonFileTarget target;
    private final JsonEntityList<PlantSpecies> species;
    private List<ApplicationWarning> warnings = List.of();

    public JsonPlantSpeciesRepository(@Value("${app.user.data-storage-location}") File folder,
                                      @Value("${app.user.data-storage-location-archive}") File archiveFolder,
                                      ObjectMapper mapper) {
        this.target = new JsonFileTarget("species", folder, archiveFolder, mapper);
        this.species = new JsonEntityList<>(
                new JsonFileStore<>(target),
                new JsonFileLoad<>(target, PlantSpecies.class),
                PlantSpecies::getSpeciesId, PlantSpeciesKey::of);
    }

    /**
     * Loads the existing active catalogue or saves the bundled entries as its initial contents.
     * The existence check distinguishes a missing first-run file from an existing damaged file.
     *
     * @param defaultSpecies bundled entries used only when {@code species.json} is absent
     * @return successfully loaded species and any warnings for skipped entries
     * @implNote Requirement traceability: FA-15, SFA-01, NFA-02.
     */
    @Override
    public synchronized LoadResult<PlantSpecies> loadOrInitialize(List<PlantSpecies> defaultSpecies) {
        if (!target.json().exists() && !defaultSpecies.isEmpty()) {
            species.replaceAll(defaultSpecies);
        }
        LoadResult<PlantSpecies> result = species.load();
        warnings = result.warnings();
        return result;
    }

    /**
     * Replaces and persists the complete active catalogue, for initialization or explicit reset.
     * @implNote Requirement traceability: NFA-02; reset is an agreed extension without a dedicated
     * requirement ID in the current specification.
     */
    @Override
    public synchronized void replaceAllSpecies(List<PlantSpecies> replacement) {
        species.replaceAll(replacement);
        warnings = List.of();
    }

    /**
     * Adds a species to the active catalogue. Duplicate botanical names are rejected by its key.
     *
     * @param item species to persist
     * @return an empty warning list after a successful write
     * @throws ConflictException if another entry has the same normalized botanical name
     */
    @Override
    public List<ApplicationWarning> addPlantSpecies(PlantSpecies item) {
        ChangeResult result = species.add(item);
        return switch (result.outcome()) {
            case DONE -> List.of();
            case DUPLICATE -> throw new ConflictException(UserCode.PLANT_SPECIES_NAME_ALREADY_USED);
            case NOT_FOUND -> throw new IllegalStateException("Adding a species cannot return NOT_FOUND");
        };
    }

    /** Updates an existing entry by ID and rejects a duplicate botanical name. */
    @Override
    public List<ApplicationWarning> updatePlantSpecies(PlantSpecies item) {
        ChangeResult result = species.replace(item);
        return switch (result.outcome()) {
            case DONE -> List.of();
            case NOT_FOUND -> throw new NotFoundException(UserCode.PLANT_SPECIES_NOT_FOUND);
            case DUPLICATE -> throw new ConflictException(UserCode.PLANT_SPECIES_NAME_ALREADY_USED);
        };
    }

    /** Deletes an existing entry by ID. Referential checks belong to the application service. */
    @Override
    public List<ApplicationWarning> deletePlantSpecies(PlantSpecies item) {
        ChangeResult result = species.delete(item);
        return switch (result.outcome()) {
            case DONE -> List.of();
            case NOT_FOUND -> throw new NotFoundException(UserCode.PLANT_SPECIES_NOT_FOUND);
            case DUPLICATE -> throw new IllegalStateException("Deleting a species cannot return DUPLICATE");
        };
    }

    /** Returns an immutable snapshot of the active catalogue. */
    @Override
    public List<PlantSpecies> findAllSpecies() {
        return species.findAll();
    }

    /** Finds one species by its stable catalogue ID. */
    @Override
    public Optional<PlantSpecies> findSpeciesById(String id) {
        return species.findById(id);
    }

    /** Returns warnings from the most recent active-catalogue load. */
    @Override
    public List<ApplicationWarning> getWarnings() {
        return warnings;
    }

    /**
     * Defines duplicate active-catalogue entries by botanical name, ignoring repeated
     * whitespace and letter case. The normalized name is a temporary comparison key;
     * the original catalogue value is persisted unchanged.
     */
    private record PlantSpeciesKey(String botanicalName) {
        static PlantSpeciesKey of(PlantSpecies species) {
            String name = species.getBotanicalName() == null ? ""
                    : species.getBotanicalName().strip().replaceAll("(?U)\\s+", " ").toLowerCase(Locale.ROOT);
            return new PlantSpeciesKey(name);
        }
    }
}
