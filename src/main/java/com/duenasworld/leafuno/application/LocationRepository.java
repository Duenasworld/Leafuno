package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;

import java.util.List;
import java.util.Optional;

/**
 * Defines location operations required by application services.
 * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-15, FA-16, NFA-08.
 */
public interface LocationRepository {

    /** Loads persisted locations into the repository and returns any recoverable messages.
     * @implNote Requirement traceability: FA-15, FA-18, FA-19.
     */
    List <UserMessage> load();

    /** Returns an immutable snapshot of the locations currently held in memory.
     * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-07, FA-13, NFA-03.
     */
    List<Location> findAllLocations();

    /** Finds a location by its stable identifier.
     * @implNote Requirement traceability: FA-02, FA-03, FA-04, FA-05.
     */
    Optional<Location> findLocationById(String id);

    /** Persists a new location and returns any messages produced during storage.
     * @implNote Requirement traceability: FA-01, FA-16, FA-19, NFA-02.
     */
    List<UserMessage> addLocation(Location location);

    /** Updates an existing location with the supplied values.
     * @implNote Requirement traceability: FA-02, FA-16, FA-19, NFA-02.
     */
    CRUDResult<Location> updateLocation(Location location, LocationUpdateDeleteInput input);

    /** Deletes an existing location and persists the change.
     * @implNote Requirement traceability: FA-03, FA-16, FA-19, NFA-02.
     */
    CRUDResult<Location> deleteLocation(Location location, String modifiedBy) ;
}
