package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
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

    @Test
    void combinesWarningsFromBothCatalogues() {
        ApplicationWarning bundledWarning = new ApplicationWarning(UserCode.CATALOG_NOT_FOUND);
        ApplicationWarning userWarning = new ApplicationWarning(UserCode.CATALOG_READ_FAILED);
        PlantSpeciesService service = new PlantSpeciesService(
                new FakeSpeciesRepository(List.of(), List.of(bundledWarning)),
                new FakeUserSpeciesRepository(List.of(), List.of(userWarning)));

        assertEquals(List.of(bundledWarning, userWarning), service.getWarnings());
    }

    private static PlantSpecies species(String id) {
        PlantSpecies species = new PlantSpecies();
        species.setId(id);
        return species;
    }

    private static class FakeSpeciesRepository implements PlantSpeciesRepository {
        private final List<PlantSpecies> species;
        private final List<ApplicationWarning> warnings;

        private FakeSpeciesRepository(List<PlantSpecies> species) {
            this(species, List.of());
        }

        private FakeSpeciesRepository(List<PlantSpecies> species, List<ApplicationWarning> warnings) {
            this.species = species;
            this.warnings = warnings;
        }

        @Override public List<PlantSpecies> findAllSpecies() { return species; }
        @Override public Optional<PlantSpecies> findSpeciesById(String id) {
            return species.stream().filter(item -> item.getId().equals(id)).findFirst();
        }
        @Override public List<ApplicationWarning> getWarnings() {
            return warnings;
        }
    }

    private static final class FakeUserSpeciesRepository extends FakeSpeciesRepository
            implements PlantSpeciesUserRepository {
        private FakeUserSpeciesRepository(List<PlantSpecies> species) {
            super(species);
        }

        private FakeUserSpeciesRepository(List<PlantSpecies> species, List<ApplicationWarning> warnings) {
            super(species, warnings);
        }

        @Override public List<ApplicationWarning> addPlantSpecies(PlantSpecies species) {
            return List.of();
        }
        @Override public List<ApplicationWarning> updatePlantSpecies(PlantSpecies species) {
            return List.of();
        }
        @Override public List<ApplicationWarning> deletePlantSpecies(PlantSpecies species) {
            return List.of();
        }
    }
}
