package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.LocationRepository;
import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implements location operations using an in-memory list backed by a JSON file.
 * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-15, FA-16, FA-19, NFA-02, NFA-03, NFA-08, NFA-09.
 */
@Repository
public class JsonLocationRepository implements LocationRepository {

    private final JsonEntityList<Location> locations;

    /** @implNote Requirement traceability: FA-15, FA-16, NFA-02, NFA-08, NFA-09. */
    public JsonLocationRepository(@Value("${app.user.data-storage-location}") File folder,
                                  @Value("${app.user.data-storage-location-archive}") File archiveFolder,
                                  ObjectMapper mapper) {
        JsonFileTarget target = new JsonFileTarget("location", folder, archiveFolder, mapper);
        this.locations = new JsonEntityList<>(
                new JsonFileStore<>(target, OccuredAt.SAVE_STORE_NEW_LOCATION_ENTRY),
                new JsonFileLoad<>(target, Location.class, OccuredAt.LOAD_LOCATIONS),
                Location::getId, LocationKey::of);
    }

    /** @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-03. */
    @Override public List<UserMessage> load() { return locations.load(); }
    /** @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-07, FA-13, NFA-03. */
    @Override public List<Location> findAllLocations() { return locations.findAll(); }
    /** @implNote Requirement traceability: FA-02, FA-03, FA-04, FA-05. */
    @Override public Optional<Location> findLocationById(String id) { return locations.findById(id); }


    @Override
    /** @implNote Requirement traceability: FA-01, FA-16, FA-19, NFA-02. */
    public List<UserMessage> addLocation(Location location) {
        ChangeResult r = locations.add(location);
        return switch (r.outcome()) {
            case DONE -> List.of();
            case DUPLICATE -> List.of(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.LOCATION_NAME_ALREADY_USED,
                    OccuredAt.LOCATION_CREATE_PROCESS,
                    location.getCreatedBy(),
                    "Location: " + location.getRoomName() + " - " + location.getSpotName()));
            case SAVE_FAILED -> r.messages();
            case NOT_FOUND -> throw new IllegalStateException("add cannot return NOT_FOUND");
        };
    }
    @Override
    /** @implNote Requirement traceability: FA-02, FA-16, FA-19, NFA-02. */
    public CRUDResult<Location> updateLocation(Location location, LocationUpdateDeleteInput input) {
        Location  locationToUpdate = new Location();

        // set values based on update request
        locationToUpdate.setId(input.id());
        locationToUpdate.setRoomName(input.roomName());
        locationToUpdate.setSpotName(input.spotName());
        locationToUpdate.setLightLevel(input.lightLevel());
        locationToUpdate.setTemperatureLevel(input.temperatureLevel());
        locationToUpdate.setUpdatedBy(input.updatedBy());
        locationToUpdate.setChangeDateTime(LocalDateTime.now());

        // use existing values for values which remain
        locationToUpdate.setCreatedBy(location.getCreatedBy());
        locationToUpdate.setCreationDateTime(location.getCreationDateTime());

        ChangeResult r = locations.replace(locationToUpdate);
        return switch (r.outcome()) {
            case DONE -> new CRUDResult<>(locationToUpdate, List.of());
            case NOT_FOUND -> new CRUDResult<>(null, List.of(new UserMessage(
                    UserMessage.Type.ERROR, UserCode.LOCATION_NOT_FOUND,
                    OccuredAt.LOCATION_UPDATE_PROCESS, input.updatedBy(), "Id: " + location.getId())));
            case DUPLICATE -> new CRUDResult<>(location, List.of(new UserMessage(
                    UserMessage.Type.ERROR, UserCode.LOCATION_NAME_ALREADY_USED,
                    OccuredAt.LOCATION_UPDATE_PROCESS, input.updatedBy(),
                    "Location: " + input.roomName() + " - " + input.spotName())));
            case SAVE_FAILED -> new CRUDResult<>(location, r.messages());
        };
    }
    @Override
    /** @implNote Requirement traceability: FA-03, FA-16, FA-19, NFA-02. */
    public CRUDResult<Location> deleteLocation(Location location, String modifiedBy) {
        ChangeResult r = locations.delete(location);
        return switch (r.outcome()) {
            case DONE -> new CRUDResult<>(null, List.of());
            case NOT_FOUND -> new CRUDResult<>(null, List.of(new UserMessage(
                    UserMessage.Type.ERROR, UserCode.LOCATION_NOT_FOUND,
                    OccuredAt.LOCATION_DELETE_PROCESS, modifiedBy, "Id: " + location.getId())));
            case SAVE_FAILED -> new CRUDResult<>(location, r.messages());
            case DUPLICATE -> throw new IllegalStateException("delete cannot return DUPLICATE");
        };
    }
    /** Normalized uniqueness key for a location.
     * @implNote Requirement traceability: FA-01, FA-02.
     */
    private record LocationKey(String roomName, String spotName) {
        static JsonLocationRepository.LocationKey of(Location l) {
            String name = l.getRoomName() == null ? ""
                    : l.getRoomName().trim().toLowerCase(Locale.ROOT);
            String spot = l.getSpotName() == null ? ""
                    : l.getSpotName().trim().toLowerCase(Locale.ROOT);
            return new LocationKey(name, spot);
        }
    }
}
