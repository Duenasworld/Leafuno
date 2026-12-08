package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.LocationCRUDResult;
import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Coordinates the location use cases that are currently implemented. */
@Service
public class LocationService {

    private final LocationRepository locationRepository;


    /** Creates the service with its location repository. */
    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    /** Returns the locations currently held by the repository. */
    public List<Location> getAllLocations() {
        return locationRepository.findAllLocations();
    }

    /** Finds a location by its identifier. */
    public Optional<Location> findLocationById(String id) {
        return locationRepository.findLocationById(id);
    }

    /** Creates a location, persists it, and returns any storage messages. */
    public LocationCRUDResult createLocation(LocationCreateInput input) {
        Location location = Location.createNew(
                input.roomName(),
                input.spotName(),
                input.lightLevel(),
                input.temperatureLevel(),
                input.locationNotes(),
                input.createdBy()
        );
        List<UserMessage> userMessages = locationRepository.addLocation(location);
        return new LocationCRUDResult(location, userMessages);
    }

}
