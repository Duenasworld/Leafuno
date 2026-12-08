package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.PlantRepository;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.List;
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
                Plant::getId);
    }

    @Override public List<UserMessage> load() { return plants.load(); }
    @Override public List<Plant> findAllPlants() { return plants.findAll(); }
    @Override public Optional<Plant> findPlantById(String id) { return plants.findById(id); }
    @Override public List<UserMessage> addPlant(Plant plant) { return plants.add(plant); }
}
