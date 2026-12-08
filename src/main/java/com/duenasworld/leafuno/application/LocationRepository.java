package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;

import java.util.List;
import java.util.Optional;

/** Defines location operations required by application services. */
public interface LocationRepository {

    /** Loads persisted locations into the repository and returns any recoverable messages. */
    List <UserMessage> load();

    /** Returns an immutable snapshot of the locations currently held in memory. */
    List<Location> findAllLocations();

    /** Finds a location by its stable identifier. */
    Optional<Location> findLocationById(String id);

    /** Persists a new location and returns any messages produced during storage. */
    List<UserMessage> addLocation(Location location);

    /** Update an existing location with new input value provided */
    CRUDResult<Location> updateLocation(Location locationm, LocationUpdateDeleteInput input);

    /** Deletes an existing location and persists the change. */
    CRUDResult<Location> deleteLocation(Location location, String modifiedBy) ;
}
