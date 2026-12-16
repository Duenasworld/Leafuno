package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.LocationRepository;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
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
 * Implements the location repository port with an in-memory collection and a JSON file.
 *
 * <p>{@link JsonEntityList} coordinates each change: it checks the requested
 * operation against the current in-memory list, asks {@link JsonFileStore} to
 * persist a candidate list, and only then replaces the visible in-memory state.
 * {@link JsonFileLoad} populates the collection at startup and may return
 * non-fatal warnings for entries it skips.</p>
 *
 * <p>This class translates repository outcomes into application-facing
 * exceptions: duplicate keys become {@link ConflictException}, missing records
 * become {@link NotFoundException}, and storage failures are propagated as
 * {@code StorageException}. It does not perform form-field validation or check
 * whether plants refer to a location; those are handled by application services.</p>
 *
 * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-15, FA-16, FA-19, NFA-02, NFA-03, NFA-08, NFA-09.
 */
@Repository
public class JsonLocationRepository implements LocationRepository {

    private final JsonEntityList<Location> locations;

    /**
     * Creates the JSON-backed collection using the configured data and archive folders.
     * The same file target is supplied to the loader and store so both operate on
     * the location data file and its backup/archive paths.
     *
     * @param folder configured folder containing the location JSON file
     * @param archiveFolder configured folder for rotated backups
     * @param mapper Jackson mapper used to read and write JSON
     * @implNote Requirement traceability: FA-15, FA-16, NFA-02, NFA-08, NFA-09.
     */
    public JsonLocationRepository(@Value("${app.user.data-storage-location}") File folder,
                                  @Value("${app.user.data-storage-location-archive}") File archiveFolder,
                                  ObjectMapper mapper) {
        JsonFileTarget target = new JsonFileTarget("location", folder, archiveFolder, mapper);
        this.locations = new JsonEntityList<>(
                new JsonFileStore<>(target),
                new JsonFileLoad<>(target, Location.class),
                Location::getId, LocationKey::of);
    }

    /**
     * Loads persisted locations into memory, replacing the current in-memory contents.
     * Recoverable entry-level problems are returned as warnings with the valid items.
     * A whole-file read or structure failure is propagated as a storage exception.
     *
     * @return loaded locations and any non-fatal warnings
     * @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-03.
     */
    @Override
    public LoadResult<Location> load() {
        return locations.load();
    }

    /**
     * Returns a stable, immutable snapshot of the locations currently held in memory.
     * This method does not reread the JSON file.
     *
     * @return immutable snapshot of the current location list
     * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-07, FA-13, NFA-03.
     */
    @Override
    public List<Location> findAllLocations() {
        return locations.findAll();
    }

    /**
     * Looks up a location in the current in-memory collection by ID.
     * This method does not reread the JSON file.
     *
     * @param id location ID to find
     * @return the matching location, or {@link Optional#empty()} if it is not in memory
     * @implNote Requirement traceability: FA-02, FA-03, FA-04, FA-05.
     */
    @Override
    public Optional<Location> findLocationById(String id) {
        return locations.findById(id);
    }

    /**
     * Checks the normalized uniqueness key and persists a new location.
     *
     * <p>For duplicate detection, the repository creates a temporary key from the
     * location and spot names. It trims whitespace and converts both values to
     * lowercase, regardless of their original capitalization. This key is used
     * only for comparison; the original {@link Location} values are saved unchanged.
     * A missing spot name is treated like an empty one. The duplicate check happens
     * before the file is written; memory changes only after persistence succeeds.</p>
     *
     * @param location new location to add
     * @return the same location after it has been persisted
     * @throws ConflictException if another location has the same normalized key
     * @throws StorageException if writing the candidate list fails
     * @implNote Requirement traceability: FA-01, FA-16, FA-19, NFA-02.
     */
    @Override
    public Location addLocation(Location location) {
        ChangeResult result = locations.add(location);
        return switch (result.outcome()) {
            case DONE -> location;
            case DUPLICATE -> throw new ConflictException(UserCode.LOCATION_NAME_ALREADY_USED);
            case NOT_FOUND -> throw new IllegalStateException("Adding a location cannot return NOT_FOUND");
        };
    }

    /**
     * Builds and persists an updated location while retaining its identity and creation metadata.
     *
     * <p>The submitted values replace the name, spot, light level, temperature,
     * notes, updating user, and change timestamp. The original ID, creator, and
     * creation timestamp are retained from {@code location}. The repository
     * checks that the ID still exists and that the new normalized key is unique
     * before saving. This method does not compare versions, so it does not detect
     * whether an already-open form contains older values.</p>
     *
     * @param location current location used to retain identity and creation metadata
     * @param input requested replacement values
     * @return the updated location after persistence succeeds
     * @throws NotFoundException if the ID is no longer present in the in-memory collection
     * @throws ConflictException if another location has the requested normalized key
     * @throws StorageException if writing the candidate list fails
     * @implNote Requirement traceability: FA-02, FA-16, FA-19, NFA-02.
     */
    @Override
    public Location updateLocation(Location location, LocationUpdateDeleteInput input) {
        Location locationToUpdate = new Location();
        locationToUpdate.setId(input.id());
        // Editable values come from the submitted request.
        locationToUpdate.setLocationName(input.locationName());
        locationToUpdate.setSpotName(input.spotName());
        locationToUpdate.setLightLevel(input.lightLevel());
        locationToUpdate.setTemperatureLevel(input.temperatureLevel());
        locationToUpdate.setLocationNotes(input.locationNotes());
        locationToUpdate.setUpdatedBy(input.updatedBy());
        locationToUpdate.setUpdateDateTime(LocalDateTime.now());

        // Preserve creation metadata.
        locationToUpdate.setCreatedBy(location.getCreatedBy());
        locationToUpdate.setCreationDateTime(location.getCreationDateTime());

        ChangeResult result = locations.replace(locationToUpdate);
        return switch (result.outcome()) {
            case DONE -> locationToUpdate;
            case NOT_FOUND -> throw new NotFoundException(UserCode.LOCATION_NOT_FOUND);
            case DUPLICATE -> throw new ConflictException(UserCode.LOCATION_NAME_ALREADY_USED);
        };
    }

    /**
     * Deletes a location by ID from the current in-memory collection and JSON file.
     * The application service must first ensure that no plants refer to this
     * location; this repository does not own that cross-entity rule.
     *
     * @param id ID of the location to delete
     * @throws NotFoundException if no location with this ID is present
     * @throws StorageException if the remaining location list cannot be persisted
     * A normal return means deletion and persistence both succeeded.
     * @implNote Requirement traceability: FA-03, FA-16, FA-19, NFA-02.
     */
    @Override
    public void deleteLocation(String id) {
        Location location = locations.findById(id)
                .orElseThrow(() -> new NotFoundException(UserCode.LOCATION_NOT_FOUND));

        ChangeResult result = locations.delete(location);
        switch (result.outcome()) {
            case DONE -> { }
            case NOT_FOUND -> throw new NotFoundException(UserCode.LOCATION_NOT_FOUND);
            case DUPLICATE -> throw new IllegalStateException("Deleting a location cannot return DUPLICATE");
        }
    }

    /**
     * Represents the fields used to decide whether two locations have the same name.
     * The key is created from stripped, whitespace-collapsed, lowercase values; null name values
     * normalize to empty strings. This lets an omitted spot name compare
     * consistently with a blank one. Valid requests still require a location name.
     */
    private record LocationKey(String locationName, String spotName) {
        /**
         * Builds the normalized key used by {@link JsonEntityList#add(Object)} and replace.
         * @param location location whose names form the comparison key
         * @return key with normalized names
         */
        static LocationKey of(Location location) {
            String name = location.getLocationName() == null
                    ? ""
                    : location.getLocationName().strip().replaceAll("(?U)\\s+", " ").toLowerCase(Locale.ROOT);
            String spot = location.getSpotName() == null
                    ? ""
                    : location.getSpotName().strip().replaceAll("(?U)\\s+", " ").toLowerCase(Locale.ROOT);
            return new LocationKey(name, spot);
        }
    }
}
