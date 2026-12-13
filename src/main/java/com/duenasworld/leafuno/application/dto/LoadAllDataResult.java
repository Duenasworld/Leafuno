package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.List;

/**
 * Holds the startup catalogue, locations, plants, and messages in one return value.
 * @implNote Requirement traceability: FA-15, FA-19.
 */
public record LoadAllDataResult(
        List<PlantSpecies> species,
        List<Location> locations,
        List<Plant> plants,
        List<UserMessage> userMessages
) {
}
