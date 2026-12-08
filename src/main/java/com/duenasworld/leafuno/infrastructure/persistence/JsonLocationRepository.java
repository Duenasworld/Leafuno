package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.LocationRepository;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.List;
import java.util.Optional;

/** Implements location operations using an in-memory list backed by a JSON file. */
@Repository
public class JsonLocationRepository implements LocationRepository {

    private final JsonEntityList<Location> locations;

    public JsonLocationRepository(@Value("${app.user.data-storage-location}") File folder,
                                  @Value("${app.user.data-storage-location-archive}") File archiveFolder,
                                  ObjectMapper mapper) {
        JsonFileTarget target = new JsonFileTarget("location", folder, archiveFolder, mapper);
        this.locations = new JsonEntityList<>(
                new JsonFileStore<>(target, OccuredAt.SAVE_STORE_NEW_LOCATION_ENTRY),
                new JsonFileLoad<>(target, Location.class, OccuredAt.LOAD_LOCATIONS),
                Location::getId);
    }

    @Override public List<UserMessage> load() { return locations.load(); }
    @Override public List<Location> findAllLocations() { return locations.findAll(); }
    @Override public Optional<Location> findLocationById(String id) { return locations.findById(id); }
    @Override public List<UserMessage> addLocation(Location location) { return locations.add(location); }

}
