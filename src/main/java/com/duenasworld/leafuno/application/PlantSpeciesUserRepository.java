package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.List;

/**
 * Defines lookup and future modification operations for user-defined plant species.
 * @implNote Requirement traceability: SFA-01; modification methods are currently placeholders.
 */
public interface PlantSpeciesUserRepository extends PlantSpeciesRepository {

    /** @implNote Requirement traceability: SFA-01 (not implemented in the current repository). */
    List<ApplicationWarning> addPlantSpecies(PlantSpecies species);

    /** @implNote Requirement traceability: SFA-01 (not implemented in the current repository). */
    List<ApplicationWarning> updatePlantSpecies(PlantSpecies species);

    /** @implNote Requirement traceability: SFA-01 (not implemented in the current repository). */
    List<ApplicationWarning> deletePlantSpecies(PlantSpecies species);
}
