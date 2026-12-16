package com.duenasworld.leafuno.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlantSpeciesTest {

    @Test
    void defaultsMissingHumidityToNotSpecified() {
        PlantSpecies species = new PlantSpecies();

        species.setHumidityLevel(null);

        assertEquals(HumidityLevel.NOT_SPECIFIED, species.getHumidityLevel());
    }

    @Test
    void keepsAnExplicitHumidityLevel() {
        PlantSpecies species = new PlantSpecies();

        species.setHumidityLevel(HumidityLevel.HIGH);

        assertEquals(HumidityLevel.HIGH, species.getHumidityLevel());
    }
}
