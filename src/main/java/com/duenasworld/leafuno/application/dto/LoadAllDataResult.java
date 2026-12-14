package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.List;

/**
 * Holds startup data and non-fatal loading warnings in one return value.
 * @implNote Requirement traceability: FA-15, FA-19.
 */
public record LoadAllDataResult(
        List<PlantSpecies> species,
        List<Location> locations,
        List<Plant> plants,
        List<ApplicationWarning> warnings
) {
    public LoadAllDataResult {
        species = List.copyOf(species);
        locations = List.copyOf(locations);
        plants = List.copyOf(plants);
        warnings = List.copyOf(warnings);
    }
}
