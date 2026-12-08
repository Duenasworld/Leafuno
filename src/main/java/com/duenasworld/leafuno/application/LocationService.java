package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Coordinates the location use cases that are currently implemented.
 */
@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final PlantRepository plantRepository;

    public LocationService(
            LocationRepository locationRepository,
            PlantRepository plantRepository
    ) {
        this.locationRepository = locationRepository;
        this.plantRepository = plantRepository;
    }

    /**
     * Returns the locations currently held by the repository.
     */
    public List<Location> getAllLocations() {
        return locationRepository.findAllLocations();
    }

    /**
     * Finds a location by its identifier.
     */
    public Optional<Location> findLocationById(String id) {
        return locationRepository.findLocationById(id);
    }

    /**
     * Creates a location, persists it, and returns any storage messages.
     */
    public CRUDResult<Location> createLocation(LocationCreateInput input) {
        Location location = Location.createNew(
                input.roomName(),
                input.spotName(),
                input.lightLevel(),
                input.temperatureLevel(),
                input.locationNotes(),
                input.createdBy()
        );
        List<UserMessage> userMessages = locationRepository.addLocation(location);
        // when ok return new location, else return null as object
        return new CRUDResult<>(userMessages.isEmpty() ? location : null, userMessages);
    }

    /**
     * Updates the given location
     * @param input  parameter that could potentially change
     * @return either null or updated location , userMessage: either blank when ok or holds error messages
     */
    public CRUDResult<Location> updateLocation(LocationUpdateDeleteInput input) {
        Optional<Location> location = findLocationById(input.id());

        if (location.isEmpty()) {
            List<UserMessage> userMessages = new ArrayList<>();
            userMessages.add(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.LOCATION_NOT_FOUND,
                    OccuredAt.LOCATION_UPDATE_PROCESS,
                    input.updatedBy(),
                    "Id: " + input.id() + " roomName: " + input.roomName() + " spotName: " + input.spotName()
            ));
            return new CRUDResult<>(null, userMessages);
        }

        return locationRepository.updateLocation(location.get(), input);

    }

    /**
     * Deletes the requested location
     * @param input  Data from Record
     * @return either location object or null, UserMessages -> empty when ok, or message what failed
     */
    public CRUDResult<Location> deleteLocation(LocationUpdateDeleteInput input) {
        List<UserMessage> userMessages = new ArrayList<>();
        Optional<Location> location = findLocationById(input.id());

        // given location is not found
        if (location.isEmpty()) {
            userMessages.add(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.LOCATION_NOT_FOUND,
                    OccuredAt.LOCATION_DELETE_PROCESS,
                    input.updatedBy(),
                    "LocationID: " + input.id() + " roomName: " + input.roomName() + " spotName: " + input.spotName()
            ));
            return new CRUDResult<>(null, userMessages);
        }

        // Check if any plant is still mapped to the location
        List<String> plantNames = plantsAssignedToLocation(input.id());
        if (!plantNames.isEmpty()) {
            userMessages.add(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.LOCATION_HAS_STILL_PLANTS,
                    OccuredAt.LOCATION_DELETE_PROCESS,
                    input.updatedBy(),
                    String.join(", ", plantNames)
            ));
            return new CRUDResult<>(null, userMessages);
        }
        return locationRepository.deleteLocation(location.get(), input.updatedBy());
    }

    public boolean hasPlantsAssignedToLocation(String locationId) {
        return plantRepository.findAllPlants().stream()
                .anyMatch(plant -> locationId.equals(plant.getLocationId()));
    }

    public List<String> plantsAssignedToLocation(String locationId) {
        return plantRepository.findAllPlants().stream()
                .filter(plant -> locationId.equals(plant.getLocationId()))
                .map(Plant::getPersonalName)
                .toList();

    }
}
