package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.PlantRepository;
import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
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
 * Implements plant inventory operations using an in-memory list backed by a JSON file.
 * @implNote Requirement traceability: FA-04, FA-05, FA-06, FA-11, FA-15, FA-16, FA-19, NFA-02, NFA-03, NFA-08, NFA-09.
 */
@Repository
public class JsonPlantRepository implements PlantRepository {

    private final JsonEntityList<Plant> plants;
    private final Clock clock;

    /** @implNote Requirement traceability: FA-15, FA-16, NFA-02, NFA-08, NFA-09. */
    public JsonPlantRepository(@Value("${app.user.data-storage-location}") File folder,
                               @Value("${app.user.data-storage-location-archive}") File archiveFolder,
                               ObjectMapper mapper, Clock clock) {
        this.clock = clock;
        JsonFileTarget target = new JsonFileTarget("plant", folder, archiveFolder, mapper);
        this.plants = new JsonEntityList<>(
                new JsonFileStore<>(target, OccuredAt.SAVE_STORE_NEW_PLANT_ENTRY),
                new JsonFileLoad<>(target, Plant.class, OccuredAt.LOAD_PLANTS),
                Plant::getId, PlantKey::of);
    }

    /** @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-03. */
    @Override
    public List<UserMessage> load() {
        return plants.load();
    }

    /** @implNote Requirement traceability: FA-04, FA-05, FA-06, FA-07, FA-12, FA-13, NFA-03. */
    @Override
    public List<Plant> findAllPlants() {
        return plants.findAll();
    }

    /** @implNote Requirement traceability: FA-05, FA-06, FA-11. */
    @Override
    public Optional<Plant> findPlantById(String id) {
        return plants.findById(id);
    }

    /** @implNote Requirement traceability: FA-04, FA-16, FA-19, NFA-02. */
    @Override
    public List<UserMessage> addPlant(Plant plant) {
        ChangeResult r = plants.add(plant);
        return switch (r.outcome()) {
            case DONE -> List.of();
            case DUPLICATE -> List.of(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.PLANT_NAME_ALREADY_USED,
                    OccuredAt.PLANT_CREATE_PROCESS,
                    plant.getCreatedBy(),
                    "Name: " + plant.getPersonalName() + " - Location: " + plant.getLocationId()));
            case SAVE_FAILED -> r.messages();
            case NOT_FOUND -> throw new IllegalStateException("add cannot return NOT_FOUND");
        };
    }

    /** @implNote Requirement traceability: FA-05, FA-16, FA-19, NFA-02. */
    @Override
    public CRUDResult<Plant> updatePlant(Plant plant, PlantUpdateDeleteInput input) {
        Plant plantToUpdate = new Plant();

        // Take data from record
        plantToUpdate.setId(plant.getId());
        plantToUpdate.setPersonalName(input.personalName());
        plantToUpdate.setPlantSpeciesId(input.plantSpeciesId());
        plantToUpdate.setLocationId(input.locationId());
        plantToUpdate.setLastWateredDate(input.lastWateredDate());
        plantToUpdate.setPlantNotes(input.plantNotes());
        plantToUpdate.setUpdatedBy(input.updatedBy());
        plantToUpdate.setChangeDateTime(LocalDateTime.now());

        // Take data from existing plant as they don't change
        plantToUpdate.setCreationDateTime(plant.getCreationDateTime());
        plantToUpdate.setCreatedBy(plant.getCreatedBy());

        ChangeResult r = plants.replace(plantToUpdate);
        return switch (r.outcome()) {
            case DONE -> new CRUDResult<>(plantToUpdate, List.of());
            case NOT_FOUND -> new CRUDResult<>(null, List.of(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.PLANT_NOT_FOUND,
                    OccuredAt.PLANT_UPDATE_PROCESS,
                    input.updatedBy(),
                    "Id: " + plant.getId())));
            case DUPLICATE -> new CRUDResult<>(plant, List.of(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.PLANT_NAME_ALREADY_USED,
                    OccuredAt.PLANT_UPDATE_PROCESS,
                    input.updatedBy(),
                    "Name: " + input.personalName() + " - Location: " + input.locationId())));
            case SAVE_FAILED -> new CRUDResult<>(plant, r.messages());
        };
    }

    /** @implNote Requirement traceability: FA-11, FA-16, FA-19, NFA-02. */
    @Override
    public CRUDResult<Plant> updatePlantWateringDate(Plant plant, PlantWateringConfirmationInput input) {
        Plant plantToUpdate = new Plant();

        // Set new values
        plantToUpdate.setLastWateredDate(
                input.lastWateringDate().orElseGet(() -> LocalDate.now(clock))
        );
        plantToUpdate.setUpdatedBy(input.updatedBy());
        plantToUpdate.setChangeDateTime(LocalDateTime.now());

        // Take data from existing plant as they don't change
        plantToUpdate.setId(plant.getId());
        plantToUpdate.setPersonalName(plant.getPersonalName());
        plantToUpdate.setPlantSpeciesId(plant.getPlantSpeciesId());
        plantToUpdate.setLocationId(plant.getLocationId());
        plantToUpdate.setPlantNotes(plant.getPlantNotes());
        plantToUpdate.setCreationDateTime(plant.getCreationDateTime());
        plantToUpdate.setCreatedBy(plant.getCreatedBy());

        ChangeResult r = plants.replace(plantToUpdate);
        return switch (r.outcome()) {
            case DONE -> new CRUDResult<>(plantToUpdate, List.of());
            case NOT_FOUND -> new CRUDResult<>(null, List.of(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.PLANT_NOT_FOUND,
                    OccuredAt.WATERING_STATE_UPDATE,
                    input.updatedBy(),
                    "Id: " + plantToUpdate.getId())));
            case DUPLICATE -> new CRUDResult<>(plant, List.of(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.PLANT_NAME_ALREADY_USED,
                    OccuredAt.WATERING_STATE_UPDATE,
                    input.updatedBy(),
                    "Name: " + plant.getPersonalName() + " - Location: " + plant.getLocationId())));
            case SAVE_FAILED -> new CRUDResult<>(plant, r.messages());
        };

    }

    /** @implNote Requirement traceability: FA-06, FA-16, FA-19, NFA-02. */
    @Override
    public CRUDResult<Plant> deletePlant(Plant plant, String modifiedBy) {
        ChangeResult r = plants.delete(plant);
        return switch (r.outcome()) {
            case DONE -> new CRUDResult<>(null, List.of());
            case NOT_FOUND -> new CRUDResult<>(null, List.of(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.PLANT_NOT_FOUND,
                    OccuredAt.PLANT_DELETE_PROCESS,
                    modifiedBy,
                    "Id: " + plant.getId())));
            case SAVE_FAILED -> new CRUDResult<>(plant, r.messages());
            case DUPLICATE -> throw new IllegalStateException("delete cannot return DUPLICATE");
        };
    }

    /** Normalized duplicate key for a plant in a species and location.
     * @implNote Requirement traceability: FA-04, FA-05.
     */
    private record PlantKey(String name, String speciesId, String locationId) {
        static PlantKey of(Plant p) {
            String name = p.getPersonalName() == null ? ""
                    : p.getPersonalName().trim().toLowerCase(Locale.ROOT);
            return new PlantKey(name, p.getPlantSpeciesId(), p.getLocationId());
        }
    }


}
