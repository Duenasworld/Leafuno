package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.List;
import java.util.Optional;

/**
 * Repository port for the active, editable plant species catalogue.
 * The implementation persists the active catalogue; application services use this interface
 * without depending on JSON or file-system details.
 * @implNote Requirement traceability: FA-04, FA-09, FA-15, SFA-01, NFA-02, NFA-08.
 */
public interface PlantSpeciesRepository {

    /**
     * Loads the active catalogue, initializing it from the bundled defaults only when absent.
     * @param defaultSpecies bundled entries used to initialize a missing active catalogue
     * @return loaded entries and recoverable warnings
     * @implNote Requirement traceability: FA-15, SFA-01, NFA-02.
     */
    default LoadResult<PlantSpecies> loadOrInitialize(List<PlantSpecies> defaultSpecies) {
        return new LoadResult<>(findAllSpecies(), getWarnings());
    }

    /**
     * Replaces and persists the complete active catalogue.
     * Implementations must provide this operation so catalogue reset never silently relies
     * on a runtime {@link UnsupportedOperationException} fallback.
     *
     * @param replacement complete replacement list
     * @implNote Requirement traceability: NFA-02; also supports the agreed catalogue-reset extension.
     */
    void replaceAllSpecies(List<PlantSpecies> replacement);

    /** Returns all species in the active catalogue. */
    List<PlantSpecies> findAllSpecies();

    /** Finds an active catalogue species by its stable identifier. */
    Optional<PlantSpecies> findSpeciesById(String id);

    /** Returns recoverable warnings from the latest catalogue load. */
    List<ApplicationWarning> getWarnings();

    /** Adds a species; duplicate botanical names cause a conflict. */
    List<ApplicationWarning> addPlantSpecies(PlantSpecies species);

    /** Updates an existing species while retaining its identifier. */
    List<ApplicationWarning> updatePlantSpecies(PlantSpecies species);

    /** Deletes a species by ID; referential integrity is checked by the application service. */
    List<ApplicationWarning> deletePlantSpecies(PlantSpecies species);
}

