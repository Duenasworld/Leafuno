package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.PlantRepository;
import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Implements plant inventory operations using an in-memory list backed by a JSON file. */
@Repository
public class JsonPlantRepository implements PlantRepository {

    private final JsonEntityList<Plant> plants;

    public JsonPlantRepository(@Value("${app.user.data-storage-location}") File folder,
                                  @Value("${app.user.data-storage-location-archive}") File archiveFolder,
                                  ObjectMapper mapper) {
        JsonFileTarget target = new JsonFileTarget("plant", folder, archiveFolder, mapper);
        this.plants = new JsonEntityList<>(
                new JsonFileStore<>(target, OccuredAt.SAVE_STORE_NEW_PLANT_ENTRY),
                new JsonFileLoad<>(target, Plant.class, OccuredAt.LOAD_PLANTS),
                Plant::getId, PlantKey::of);
    }

    @Override public List<UserMessage> load() { return plants.load(); }
    @Override public List<Plant> findAllPlants() { return plants.findAll(); }
    @Override public Optional<Plant> findPlantById(String id) { return plants.findById(id); }

    @Override
    public List<UserMessage> addPlant(Plant plant) {
        ChangeResult r = plants.add(plant);
        return switch (r.outcome()) {
            case DONE -> List.of();
            case DUPLICATE -> List.of(new UserMessage(
                    UserMessage.Type.ERROR, UserCode.PLANT_NAME_ALREADY_USED,
                    OccuredAt.PLANT_CREATE_PROCESS, plant.getCreatedBy(),
                    "Name: " + plant.getPersonalName() + " - Location: " + plant.getLocationId()));
            case SAVE_FAILED -> r.messages();
            case NOT_FOUND -> throw new IllegalStateException("add cannot return NOT_FOUND");
        };
    }

    @Override
    public CRUDResult<Plant> updatePlant(Plant plant, PlantUpdateDeleteInput input) {
        Plant plantToUpdate = new Plant();

        // Take data from record
        plantToUpdate.setId(plant.getId());

        plantToUpdate.setPersonalName(valueOrDefault(input.personalName(), plant.getPersonalName()));
        plantToUpdate.setPlantSpeciesId(valueOrDefault(input.plantSpeciesId(), plant.getPlantSpeciesId()));
        plantToUpdate.setLocationId(valueOrDefault(input.locationId(), plant.getLocationId()));
        plantToUpdate.setLastWateredDate(valueOrDefault(input.lastWateredDate(), plant.getLastWateredDate()));
        plantToUpdate.setPlantNotes(valueOrDefault(input.plantNotes(), plant.getPlantNotes()));

        // fields which will always be set when an update occurs
        plantToUpdate.setUpdatedBy(input.updatedBy());
        plantToUpdate.setChangeDateTime(LocalDateTime.now());

        // Take data from existing plant as they don't change
        plantToUpdate.setCreationDateTime(plant.getCreationDateTime());
        plantToUpdate.setCreatedBy(plant.getCreatedBy());

        ChangeResult r = plants.replace(plantToUpdate);
        return switch (r.outcome()) {
            case DONE -> new CRUDResult<>(plantToUpdate, List.of());
            case NOT_FOUND -> new CRUDResult<>(null, List.of(new UserMessage(
                    UserMessage.Type.ERROR, UserCode.PLANT_NOT_FOUND,
                    OccuredAt.PLANT_UPDATE_PROCESS, input.updatedBy(), "Id: " + plant.getId())));
            case DUPLICATE -> new CRUDResult<>(plant, List.of(new UserMessage(
                    UserMessage.Type.ERROR, UserCode.PLANT_NAME_ALREADY_USED,
                    OccuredAt.PLANT_UPDATE_PROCESS, input.updatedBy(),
                    "Name: " + input.personalName() + " - Location: " + input.locationId())));
            case SAVE_FAILED -> new CRUDResult<>(plant, r.messages());
        };
    }
    @Override
    public CRUDResult<Plant> deletePlant(Plant plant, String modifiedBy) {
        ChangeResult r = plants.delete(plant);
        return switch (r.outcome()) {
            case DONE -> new CRUDResult<>(null, List.of());
            case NOT_FOUND -> new CRUDResult<>(null, List.of(new UserMessage(
                    UserMessage.Type.ERROR, UserCode.PLANT_NOT_FOUND,
                    OccuredAt.PLANT_DELETE_PROCESS, modifiedBy, "Id: " + plant.getId())));
            case SAVE_FAILED -> new CRUDResult<>(plant, r.messages());
            case DUPLICATE -> throw new IllegalStateException("delete cannot return DUPLICATE");
        };
    }
    private record PlantKey(String name, String speciesId, String locationId) {
        static PlantKey of(Plant p) {
            String name = p.getPersonalName() == null ? ""
                    : p.getPersonalName().trim().toLowerCase(Locale.ROOT);
            return new PlantKey(name, p.getPlantSpeciesId(), p.getLocationId());
        }
    }

    // Für Strings (behält alten Wert bei null oder leerem String)
    private String valueOrDefault(String newValue, String fallback) {
        return (newValue == null || newValue.isBlank()) ? fallback : newValue;
    }

    // Für andere Typen wie Integer, Long oder LocalDate (behält alten Wert bei null)
    private <T> T valueOrDefault(T newValue, T fallback) {
        return newValue != null ? newValue : fallback;
    }


}
