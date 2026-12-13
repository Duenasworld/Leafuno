package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.List;

/**
 * Defines lookup and future modification operations for user-defined plant species.
 * @implNote Requirement traceability: SFA-01; modification methods are currently placeholders.
 */
public interface PlantSpeciesUserRepository extends PlantSpeciesRepository {

    /** @implNote Requirement traceability: SFA-01 (not implemented in the current repository). */
    List<UserMessage> addPlantSpecies(PlantSpecies species);

    /** @implNote Requirement traceability: SFA-01 (not implemented in the current repository). */
    List<UserMessage> updatePlantSpecies(PlantSpecies species);

    /** @implNote Requirement traceability: SFA-01 (not implemented in the current repository). */
    List<UserMessage> deletePlantSpecies(PlantSpecies species);
}
