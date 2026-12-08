package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.List;

/** Defines lookup and future modification operations for user-defined plant species. */
public interface PlantSpeciesUserRepository extends PlantSpeciesRepository {

    List<UserMessage> addPlantSpecies(PlantSpecies species);

    List<UserMessage> updatePlantSpecies(PlantSpecies species);

    List<UserMessage> deletePlantSpecies(PlantSpecies species);



}
