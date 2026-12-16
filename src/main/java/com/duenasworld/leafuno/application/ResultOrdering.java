package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;

import java.util.Comparator;
import java.util.List;

/** Orders read-only results without changing the repository's stored order. */
final class ResultOrdering {
    private static final Comparator<String> NAMES =
            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);

    private ResultOrdering() {
    }

    static List<Plant> plants(List<Plant> plants) {
        return plants.stream().sorted(Comparator.comparing(Plant::getPersonalName, NAMES)).toList();
    }

    static List<PlantSpecies> species(List<PlantSpecies> species) {
        return species.stream().sorted(Comparator.comparing(PlantSpecies::getBotanicalName, NAMES)).toList();
    }

    static List<Location> locations(List<Location> locations) {
        return locations.stream().sorted(Comparator.comparing(Location::getLocationName, NAMES)
                .thenComparing(Location::getSpotName, NAMES)).toList();
    }
}
