package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests catalogue merging and lookups across the bundled and user-defined catalogues. */
class PlantSpeciesServiceTest {

    @Test
    void returnsBundledSpeciesBeforeUserSpeciesAndFindsBoth() {
        PlantSpecies bundled = species("bundled");
        PlantSpecies userDefined = species("custom");
        PlantSpeciesService service = new PlantSpeciesService(
                new FakeSpeciesRepository(List.of(bundled)),
                new FakeUserSpeciesRepository(List.of(userDefined))
        );

        assertEquals(List.of(bundled, userDefined), service.getAllSpecies());
        assertEquals(Optional.of(bundled), service.findSpeciesById("bundled"));
        assertEquals(Optional.of(userDefined), service.findSpeciesById("custom"));
        assertTrue(service.findSpeciesById("unknown").isEmpty());
    }

    private static PlantSpecies species(String id) {
        PlantSpecies species = new PlantSpecies();
        species.setId(id);
        return species;
    }

    private static class FakeSpeciesRepository implements PlantSpeciesRepository {
        private final List<PlantSpecies> species;

        private FakeSpeciesRepository(List<PlantSpecies> species) {
            this.species = species;
        }

        @Override public List<PlantSpecies> findAllSpecies() { return species; }
        @Override public Optional<PlantSpecies> findSpeciesById(String id) {
            return species.stream().filter(item -> item.getId().equals(id)).findFirst();
        }
        @Override public List<com.duenasworld.leafuno.domain.errorHandling.UserMessage> getMessages() {
            return List.of();
        }
    }

    private static final class FakeUserSpeciesRepository extends FakeSpeciesRepository
            implements PlantSpeciesUserRepository {
        private FakeUserSpeciesRepository(List<PlantSpecies> species) {
            super(species);
        }

        @Override public List<com.duenasworld.leafuno.domain.errorHandling.UserMessage> addPlantSpecies(PlantSpecies species) {
            return List.of();
        }
        @Override public List<com.duenasworld.leafuno.domain.errorHandling.UserMessage> updatePlantSpecies(PlantSpecies species) {
            return List.of();
        }
        @Override public List<com.duenasworld.leafuno.domain.errorHandling.UserMessage> deletePlantSpecies(PlantSpecies species) {
            return List.of();
        }
    }
}
