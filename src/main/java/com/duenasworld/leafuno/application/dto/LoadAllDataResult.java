package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.List;

/**
 * Contains all the initial lists after starting the application.
 */
public record LoadAllDataResult(
        List<PlantSpecies> species,
        List<Location> locations,
        List<Plant> plants,
        List<UserMessage> userMessages
) {
}
