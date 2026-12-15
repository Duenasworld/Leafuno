package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.List;
import java.util.Optional;

/**
 * Read access to a plant species source: the bundled catalogue or the user's own species.
 * @implNote Requirement traceability: FA-04, FA-09, FA-15, SFA-01, NFA-08.
 */
public interface PlantSpeciesRepository {

    /** Returns all species available from this catalogue source.
     * @implNote Requirement traceability: FA-04, FA-15, SFA-01.
     */
    List<PlantSpecies> findAllSpecies();

    /** Finds a species by its stable identifier.
     * @implNote Requirement traceability: FA-04, FA-09, SFA-01.
     */
    Optional<PlantSpecies> findSpeciesById(String id);

    /** Returns non-fatal messages collected while the catalogue was loaded.
     * @implNote Requirement traceability: FA-15, FA-19, SFA-01.
     */
    List<ApplicationWarning> getWarnings();
}
