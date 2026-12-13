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
 *
 * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-19, NFA-07, NFA-08.
 */
@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final PlantRepository plantRepository;
    private final LocationValidatorService locationValidator;

    public LocationService(
            LocationRepository locationRepository,
            PlantRepository plantRepository,
            LocationValidatorService locationValidator) {
        this.locationRepository = locationRepository;
        this.plantRepository = plantRepository;
        this.locationValidator = locationValidator;
    }

    /**
     * Returns the locations currently held by the repository.
     *
     * @implNote Requirement traceability: FA-01, FA-02, FA-03.
     */
    public List<Location> getAllLocations() {
        return locationRepository.findAllLocations();
    }


    /**
     * Finds a location by its identifier.
     *
     * @implNote Requirement traceability: FA-02, FA-03.
     */
    public Optional<Location> findLocationById(String id) {
        return locationRepository.findLocationById(id);
    }

    /**
     * Creates and persists a location.
     *
     * @implNote Requirement traceability: FA-01, FA-16, FA-19.
     */
    public CRUDResult<Location> createLocation(LocationCreateInput input) {
        List<UserMessage> validationMessages = locationValidator.validateCreateLocation(input);
        if (!validationMessages.isEmpty()) {
            return new CRUDResult<>(null, validationMessages);
        }
        Location location = Location.createNew(
                input.roomName(),
                input.spotName(),
                input.lightLevel(),
                input.temperatureLevel(),
                input.locationNotes(),
                input.createdBy()
        );
        validationMessages = locationRepository.addLocation(location);
        // when ok return new location, else return null as object
        return new CRUDResult<>(validationMessages.isEmpty() ? location : null, validationMessages);
    }


    /**
     * Updates an existing location through the repository port.
     *
     * @param input values submitted for the update
     * @return the updated location or messages explaining why the update failed
     * @implNote Requirement traceability: FA-02, FA-16, FA-19, NFA-08.
     */
    public CRUDResult<Location> updateLocation(LocationUpdateDeleteInput input) {
        Optional<Location> location = findLocationById(input.id());

        // Location not found
        if (location.isEmpty()) {
            return locationNotOKResult(
                    UserCode.LOCATION_NOT_FOUND,
                    OccuredAt.LOCATION_UPDATE_PROCESS,
                    input.updatedBy(),
                    input.roomName() + " - " + input.spotName()
            );
        }
        List<UserMessage> validationMessages = locationValidator.validateUpdateLocation(input);
        if (!validationMessages.isEmpty()) {
            return new CRUDResult<>(null, validationMessages);
        }

        return locationRepository.updateLocation(location.get(), input);

    }

    /**
     * Prevents deletion while plants still reference the location, then delegates persistence.
     *
     * @param input location identifier and audit information
     * @return messages if deletion is blocked or fails
     * @implNote Requirement traceability: FA-03, FA-16, FA-19, NFA-08.
     */
    public CRUDResult<Location> deleteLocation(LocationUpdateDeleteInput input) {
        Optional<Location> location = findLocationById(input.id());

        // given location is not found
        if (location.isEmpty()) {
            return locationNotOKResult(
                    UserCode.LOCATION_NOT_FOUND,
                    OccuredAt.LOCATION_UPDATE_PROCESS,
                    input.updatedBy(),
                   input.roomName() + " - " + input.spotName()
            );
        }
        // Check if any plant is still mapped to the location
        List<String> plantNames = plantsAssignedToLocation(input.id());
        if (!plantNames.isEmpty()) {
            return locationNotOKResult(
                    UserCode.LOCATION_HAS_STILL_PLANTS,
                    OccuredAt.LOCATION_DELETE_PROCESS,
                    input.updatedBy(),
                    String.join(", ", plantNames)
            );
        }
        return locationRepository.deleteLocation(location.get(), input.updatedBy());
    }

    /**
     * @implNote Requirement traceability: FA-03.
     */
    public boolean hasPlantsAssignedToLocation(String locationId) {
        return plantRepository.findAllPlants().stream()
                .anyMatch(plant -> locationId.equals(plant.getLocationId()));
    }

    /**
     * @implNote Requirement traceability: FA-03, FA-19.
     */
    public List<String> plantsAssignedToLocation(String locationId) {
        return plantRepository.findAllPlants().stream()
                .filter(plant -> locationId.equals(plant.getLocationId()))
                .map(Plant::getPersonalName)
                .toList();

    }

    /**
     * Builds a coded result when the requested location does not exist.
     *
     * @implNote Requirement traceability: FA-19.
     */
    private CRUDResult<Location> locationNotOKResult(
            UserCode userCode,
            OccuredAt occuredAt,
            String updatedBy,
            String details
    ) {
        UserMessage message = new UserMessage(
                UserMessage.Type.ERROR,
                userCode,
                occuredAt,
                updatedBy,
                details
        );

        return new CRUDResult<>(null, List.of(message));
    }
}
