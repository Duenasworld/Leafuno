package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResultOrderingTest {
    @Test
    void sortsPlantsByPersonalName() {
        Plant first = new Plant();
        first.setPersonalName("aloe");
        Plant second = new Plant();
        second.setPersonalName("Zami");
        assertEquals(List.of(first, second), ResultOrdering.plants(List.of(second, first)));
    }

    @Test
    void sortsSpeciesByBotanicalName() {
        PlantSpecies first = new PlantSpecies();
        first.setBotanicalName("Aloe vera");
        PlantSpecies second = new PlantSpecies();
        second.setBotanicalName("Zamioculcas zamiifolia");
        assertEquals(List.of(first, second), ResultOrdering.species(List.of(second, first)));
    }

    @Test
    void sortsLocationsByNameThenSpotWithMissingSpotsLast() {
        Location first = location("Küche", "links");
        Location second = location("Küche", "rechts");
        Location noSpot = location("Küche", null);
        Location other = location("Wohnzimmer", "links");
        assertEquals(List.of(first, second, noSpot, other),
                ResultOrdering.locations(List.of(other, noSpot, second, first)));
    }

    private Location location(String name, String spot) {
        Location location = new Location();
        location.setLocationName(name);
        location.setSpotName(spot);
        return location;
    }
}
