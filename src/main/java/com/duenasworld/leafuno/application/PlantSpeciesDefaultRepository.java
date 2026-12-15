package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.List;
import java.util.Optional;

/**
 * Read-only repository port for the bundled default species catalogue.
 * This source seeds the active catalogue when its file is first created; it is not merged into
 * the active catalogue on every application start.
 * @implNote Requirement traceability: FA-15, SFA-01, NFA-08.
 */
public interface PlantSpeciesDefaultRepository {

    /** Returns all valid bundled default species. */
    List<PlantSpecies> findAllSpecies();

    /** Finds a bundled species by its stable identifier. */
    Optional<PlantSpecies> findSpeciesById(String id);

    /** Returns recoverable warnings collected while loading the bundled catalogue. */
    List<ApplicationWarning> getWarnings();
}
