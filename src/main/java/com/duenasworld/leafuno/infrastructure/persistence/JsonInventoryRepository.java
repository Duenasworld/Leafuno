package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.InventoryRepository;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Keeps plants and locations in memory while the application is running.
 * Every change is written to JSON files through the file stores; the stored
 * data is read once by {@link #loadAll()}.
 */
@Repository
public class JsonInventoryRepository implements InventoryRepository {

    private final List<Location> locations = new ArrayList<>();
    private final List<Plant> plants = new ArrayList<>();
    private final JsonFileStore<Location> locationStore;
    private final JsonFileStore<Plant> plantStore;
    private final JsonFileLoad<Location> locationLoad;
    private final JsonFileLoad<Plant> plantLoad;

    public JsonInventoryRepository(JsonFileStoreLocation locationStore,
                                   JsonFileStorePlant plantStore,
                                   JsonFileLoadLocation locationLoad,
                                   JsonFileLoadPlant plantLoad) {
        this.locationStore = locationStore;
        this.plantStore = plantStore;
        this.locationLoad = locationLoad;
        this.plantLoad = plantLoad;
    }

    /** Reads the stored files into memory and returns all problems found while loading. */
    @Override
    public synchronized List<UserMessage> loadAll() {
        LoadResult<Location> loadedLocations = locationLoad.load();
        LoadResult<Plant> loadedPlants = plantLoad.load();

        locations.clear();
        locations.addAll(loadedLocations.items());
        plants.clear();
        plants.addAll(loadedPlants.items());

        List<UserMessage> messages = new ArrayList<>(loadedLocations.messages());
        messages.addAll(loadedPlants.messages());
        return messages;
    }

    @Override
    public synchronized List<UserMessage> addLocation(Location location) {
        return addAndSave(locations, location, locationStore);
    }

    @Override
    public synchronized List<UserMessage> addPlant(Plant plant) {
        return addAndSave(plants, plant, plantStore);
    }

    /** Saves the current entries plus the new one; the in-memory list changes only after a successful save. */
    private <T> List<UserMessage> addAndSave(List<T> current, T item, JsonFileStore<T> store) {
        List<T> updated = new ArrayList<>(current);
        updated.add(item);
        List<UserMessage> messages = store.save(updated);
        if (messages.isEmpty()) {
            current.add(item);
        }
        return messages;
    }

    @Override
    public synchronized List<Location> findAllLocations() {
        return List.copyOf(locations);
    }

    @Override
    public synchronized Optional<Location> findLocationById(String id) {
        return locations.stream()
                .filter(location -> location.getId().equals(id))
                .findFirst();
    }

    @Override
    public synchronized List<Plant> findAllPlants() {
        return List.copyOf(plants);
    }

    @Override
    public synchronized Optional<Plant> findPlantById(String id) {
        return plants.stream()
                .filter(plant -> plant.getId().equals(id))
                .findFirst();
    }
}