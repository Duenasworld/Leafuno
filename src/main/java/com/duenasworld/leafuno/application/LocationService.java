package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.validation.LocationValidatorService;
import com.duenasworld.leafuno.domain.errorHandling.*;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Coordinates location use cases by validating input, applying location rules,
 * and delegating persistence to repository ports.
 *
 * <p>This service owns use-case decisions such as preventing deletion while
 * plants still refer to a location. The validator owns input checks; repositories
 * own lookup and persistence. Failures are reported through typed exceptions.</p>
 *
 * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-19, NFA-07, NFA-08.
 */
@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final LocationValidatorService locationValidator;
    private final PlantRepository plantRepository;

    /**
     * Creates the use-case coordinator with its persistence and validation dependencies.
     *
     * @param locationRepository reads and persists locations
     * @param locationValidator checks location request values
     * @param plantRepository checks whether plants still refer to a location before deletion
     */
    public LocationService(
            LocationRepository locationRepository,
            LocationValidatorService locationValidator,
            PlantRepository plantRepository) {
        this.locationRepository = locationRepository;
        this.locationValidator = locationValidator;
        this.plantRepository = plantRepository;
    }

    /**
     * Returns the locations currently held by the repository.
     *
     * @implNote Requirement traceability: FA-01, FA-02, FA-03.
     */
    public List<Location> getAllLocations() {
        return ResultOrdering.locations(locationRepository.findAllLocations());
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
     * Validates the request, creates a new domain location, and asks the repository to persist it.
     *
     * @param input values submitted by the user
     * @return the newly created location after persistence succeeds
     * @throws ValidationException if request values are invalid
     * @throws ConflictException if a location with the same normalized name already exists
     * @throws StorageException if persistence fails
     *
     * @implNote Requirement traceability: FA-01, FA-16, FA-19.
     */
    public Location createLocation(LocationCreateInput input) {
        locationValidator.validateCreateLocation(input);

        Location location = Location.createNew(
                input.locationName(),
                input.spotName(),
                input.lightLevel(),
                input.temperatureLevel(),
                input.locationNotes(),
                input.createdBy()
        );
        locationRepository.addLocation(location);

        return location;
    }


    /**
     * Validates the proposed values, confirms that the location exists, and persists the update.
     *
     * @param input values submitted for the update
     * @return the updated location after persistence succeeds
     * @throws ValidationException if request values are invalid
     * @throws NotFoundException if no location has the supplied ID
     * @throws ConflictException if the updated name conflicts with another location
     * @throws StorageException if persistence fails
     * @implNote Requirement traceability: FA-02, FA-16, FA-19, NFA-08.
     */
    public Location updateLocation(LocationUpdateDeleteInput input) {
        locationValidator.validateUpdateLocation(input);

        Location location = locationRepository.findLocationById(input.id())
                .orElseThrow(() ->
                        new NotFoundException(UserCode.LOCATION_NOT_FOUND));

        return locationRepository.updateLocation(location, input);

    }

    /**
     * Validates the request, confirms that the location exists, and prevents deletion
     * while any plants still refer to it. Otherwise, delegates deletion to the repository.
     *
     * @param input location identifier and audit information
     * @throws ValidationException if the ID or audit user is missing
     * @throws NotFoundException if no location has the supplied ID
     * @throws ConflictException if plants are still assigned to the location; the exception carries their names
     * @throws StorageException if deletion cannot be persisted
     * @implNote Requirement traceability: FA-03, FA-16, FA-19, NFA-08.
     */
    public void deleteLocation(LocationUpdateDeleteInput input) {
        locationValidator.validateDeleteLocation(input);

        Location location = locationRepository.findLocationById(input.id())
                .orElseThrow(() ->
                        new NotFoundException(UserCode.LOCATION_NOT_FOUND));


        boolean hasAssignedPlants = hasPlantsAssignedToLocation(input.id());

        if (hasAssignedPlants) {
            throw new ConflictException(UserCode.LOCATION_HAS_STILL_PLANTS,
                    plantsAssignedToLocation(input.id()));
        }

        locationRepository.deleteLocation(location.getId());
    }

    /**
     * Checks whether at least one plant refers to the supplied location ID.
     * This is a read-only check used by the delete use case.
     *
     * @param locationId ID to search for in the plant inventory
     * @return {@code true} if one or more plants use this location
     * @implNote Requirement traceability: FA-03.
     */
    public boolean hasPlantsAssignedToLocation(String locationId) {
        return plantRepository.findAllPlants().stream()
                .anyMatch(plant -> locationId.equals(plant.getLocationId()));
    }

    /**
     * Returns the display names of plants that refer to the supplied location ID.
     * The delete use case includes these names in its conflict exception.
     *
     * @param locationId ID to search for in the plant inventory
     * @return an immutable list of matching plant names; empty when no plants use the location
     * @implNote Requirement traceability: FA-03, FA-19.
     */
    public List<String> plantsAssignedToLocation(String locationId) {
        return plantRepository.findAllPlants().stream()
                .filter(plant -> locationId.equals(plant.getLocationId()))
                .map(Plant::getPersonalName)
                .toList();

    }

}
