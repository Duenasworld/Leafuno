package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.PlantRepository;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implements the plant repository port with an in-memory collection and a JSON file.
 *
 * <p>{@link JsonEntityList} checks each add, update, or delete against the current
 * in-memory list, persists the candidate list, and only then makes that list visible
 * in memory. {@link JsonFileLoad} populates the collection and can return warnings
 * for recoverable entry-level problems.</p>
 *
 * <p>This repository enforces uniqueness using a normalized plant key. It translates
 * duplicate and missing-record outcomes into typed exceptions; storage exceptions
 * from {@link JsonFileStore} are propagated. Request validation and species/location
 * reference checks belong to the application layer.</p>
 *
 * @implNote Requirement traceability: FA-04, FA-05, FA-06, FA-11, FA-15, FA-16, FA-19, NFA-02, NFA-03, NFA-08, NFA-09.
 */
@Repository
public class JsonPlantRepository implements PlantRepository {

    private final JsonEntityList<Plant> plants;
    private final Clock clock;

    /**
     * Creates the JSON-backed plant collection with the configured data/archive paths.
     * The injected clock is used when a watering confirmation omits its date.
     *
     * @param folder configured folder containing plant.json
     * @param archiveFolder configured folder for rotated backup files
     * @param mapper Jackson mapper used to read and write JSON
     * @param clock clock used to choose today's date for an undated watering confirmation
     * @implNote Requirement traceability: FA-15, FA-16, NFA-02, NFA-08, NFA-09.
     */
    public JsonPlantRepository(@Value("${app.user.data-storage-location}") File folder,
                               @Value("${app.user.data-storage-location-archive}") File archiveFolder,
                               ObjectMapper mapper, Clock clock) {
        this.clock = clock;
        JsonFileTarget target = new JsonFileTarget("plant", folder, archiveFolder, mapper);
        this.plants = new JsonEntityList<>(
                new JsonFileStore<>(target),
                new JsonFileLoad<>(target, Plant.class),
                Plant::getId, PlantKey::of);
    }

    /**
     * Loads persisted plants into memory, replacing the current in-memory contents.
     * Valid entries and recoverable entry-level warnings are returned together;
     * whole-file failures are propagated as storage exceptions.
     *
     * @return loaded plants and non-fatal warnings
     * @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-03.
     */
    @Override
    public LoadResult<Plant> load() {
        return plants.load();
    }

    /**
     * Returns an immutable snapshot of plants currently held in memory.
     * This does not reread the JSON file.
     *
     * @return current plant snapshot
     * @implNote Requirement traceability: FA-04, FA-05, FA-06, FA-07, FA-12, FA-13, NFA-03.
     */
    @Override
    public List<Plant> findAllPlants() {
        return plants.findAll();
    }

    /**
     * Finds a plant in the current in-memory collection by ID.
     *
     * @param id plant ID to find
     * @return matching plant, or {@link Optional#empty()} if absent
     * @implNote Requirement traceability: FA-05, FA-06, FA-11.
     */
    @Override
    public Optional<Plant> findPlantById(String id) {
        return plants.findById(id);
    }

    /**
     * Checks the plant's normalized uniqueness key and persists it as a new entry.
     * The key combines trimmed, case-insensitive personal name with the exact
     * species ID and location ID. The duplicate check occurs before the file write;
     * memory changes only after the write succeeds.
     *
     * @param plant validated plant to add
     * @return the same plant after persistence succeeds
     * @throws ConflictException if another plant has the same normalized key
     * @throws com.duenasworld.leafuno.domain.errorHandling.StorageException if persistence fails
     * @implNote Requirement traceability: FA-04, FA-16, FA-19, NFA-02.
     */
    @Override
    public Plant addPlant(Plant plant) {
        ChangeResult r = plants.add(plant);
        return switch (r.outcome()) {
            case DONE -> plant;
            case DUPLICATE -> throw new ConflictException(UserCode.PLANT_NAME_ALREADY_USED);
            case NOT_FOUND -> throw new IllegalStateException("add cannot return NOT_FOUND");
        };
    }

    /**
     * Builds and persists a replacement plant from the submitted update values.
     * The plant ID, creator, and creation timestamp are retained from the existing
     * plant; editable fields and update audit data come from {@code input}. The
     * updated plant is returned only after the candidate list is saved.
     *
     * <p>The repository rechecks that the ID exists and that the resulting key is
     * unique. It does not compare a version or detect stale form contents.</p>
     *
     * @param plant current plant used to retain creation metadata
     * @param input requested replacement values
     * @return updated plant after persistence succeeds
     * @throws NotFoundException if the plant ID is not in the current collection
     * @throws ConflictException if another plant has the same normalized key
     * @throws com.duenasworld.leafuno.domain.errorHandling.StorageException if persistence fails
     * @implNote Requirement traceability: FA-05, FA-16, FA-19, NFA-02.
     */
    @Override
    public Plant updatePlant(Plant plant, PlantUpdateDeleteInput input) {
        Plant plantToUpdate = new Plant();

        // Copy editable values and audit data from the update request.
        plantToUpdate.setId(plant.getId());
        plantToUpdate.setPersonalName(input.personalName());
        plantToUpdate.setPlantSpeciesId(input.plantSpeciesId());
        plantToUpdate.setLocationId(input.locationId());
        plantToUpdate.setLastWateredDate(input.lastWateredDate());
        plantToUpdate.setPlantNotes(input.plantNotes());
        plantToUpdate.setUpdatedBy(input.updatedBy());
        plantToUpdate.setUpdateDateTime(LocalDateTime.now());

        // Preserve immutable creation metadata from the existing plant.
        plantToUpdate.setCreationDateTime(plant.getCreationDateTime());
        plantToUpdate.setCreatedBy(plant.getCreatedBy());

        ChangeResult r = plants.replace(plantToUpdate);
        return switch (r.outcome()) {
            case DONE -> plantToUpdate;
            case NOT_FOUND -> throw new NotFoundException(UserCode.PLANT_NOT_FOUND);
            case DUPLICATE -> throw new ConflictException(UserCode.PLANT_NAME_ALREADY_USED);
        };
    }

    /**
     * Updates the last-watered date and update audit data while preserving the
     * plant's identity, description, notes, and creation metadata.
     * If no date was selected, today's date comes from the injected {@link Clock}.
     * The changed in-memory list is applied only after persistence succeeds.
     *
     * @param plant current plant to update
     * @param input confirmation containing the user and optional actual watering date
     * @return updated plant after persistence succeeds
     * @throws NotFoundException if the plant ID is no longer in the collection
     * @throws com.duenasworld.leafuno.domain.errorHandling.StorageException if persistence fails
     * @implNote Requirement traceability: FA-11, FA-16, FA-19, NFA-02.
     */
    @Override
    public Plant updatePlantWateringDate(Plant plant, PlantWateringConfirmationInput input) {
        Plant plantToUpdate = new Plant();

        // Use the selected past date, or today's date when the user left it empty.
        plantToUpdate.setLastWateredDate(
                input.lastWateringDate().orElseGet(() -> LocalDate.now(clock))
        );
        plantToUpdate.setUpdatedBy(input.updatedBy());
        plantToUpdate.setUpdateDateTime(LocalDateTime.now());

        // Preserve all plant data that a watering confirmation does not change.
        plantToUpdate.setId(plant.getId());
        plantToUpdate.setPersonalName(plant.getPersonalName());
        plantToUpdate.setPlantSpeciesId(plant.getPlantSpeciesId());
        plantToUpdate.setLocationId(plant.getLocationId());
        plantToUpdate.setPlantNotes(plant.getPlantNotes());
        plantToUpdate.setCreationDateTime(plant.getCreationDateTime());
        plantToUpdate.setCreatedBy(plant.getCreatedBy());

        ChangeResult r = plants.replace(plantToUpdate);
        return switch (r.outcome()) {
            case DONE -> plantToUpdate;
            case NOT_FOUND -> throw new NotFoundException(UserCode.PLANT_NOT_FOUND);
            case DUPLICATE -> throw new ConflictException(UserCode.PLANT_NAME_ALREADY_USED);
        };

    }

    /**
     * Deletes a plant by ID from the current collection and persists the remaining list.
     * A successful return has no entity value; failures are represented by exceptions.
     *
     * @param plantId ID of the plant to remove
     * @throws NotFoundException if the ID is absent
     * @throws com.duenasworld.leafuno.domain.errorHandling.StorageException if persistence fails
     * @implNote Requirement traceability: FA-06, FA-16, FA-19, NFA-02.
     */
    @Override
    public void deletePlant(String plantId) {
        Plant plant = plants.findById(plantId)
                .orElseThrow(() -> new NotFoundException(UserCode.PLANT_NOT_FOUND));
        ChangeResult r = plants.delete(plant);
        switch (r.outcome()) {
            case DONE -> { }
            case NOT_FOUND -> throw new NotFoundException(UserCode.PLANT_NOT_FOUND);
            case DUPLICATE -> throw new IllegalStateException("delete cannot return DUPLICATE");
        }
    }

    /**
     * Defines when two plants are duplicates for repository purposes: their
     * normalized personal names match without case sensitivity, and their species
     * and location IDs match exactly.
     * @implNote Requirement traceability: FA-04, FA-05.
     */
    private record PlantKey(String name, String speciesId, String locationId) {
        /**
         * Creates a normalized key from a plant. Null names normalize to empty text.
         * @param p plant whose name, species ID, and location ID form the key
         * @return comparison key with the personal name normalized
         */
        static PlantKey of(Plant p) {
            String name = p.getPersonalName() == null ? ""
                    : p.getPersonalName().strip().replaceAll("(?U)\\s+", " ").toLowerCase(Locale.ROOT);
            return new PlantKey(name, p.getPlantSpeciesId(), p.getLocationId());
        }
    }


}
