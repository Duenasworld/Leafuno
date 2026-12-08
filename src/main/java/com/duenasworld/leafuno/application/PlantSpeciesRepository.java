package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.List;
import java.util.Optional;

/** Read-only access to the plant species catalogue that is delivered with the application. */
public interface PlantSpeciesRepository {

    /** Returns all species available from this catalogue source. */
    List<PlantSpecies> findAllSpecies();

    /** Finds a species by its stable identifier. */
    Optional<PlantSpecies> findSpeciesById(String id);

    /** Returns non-fatal messages collected while the catalogue was loaded. */
    List<UserMessage> getMessages();
}
