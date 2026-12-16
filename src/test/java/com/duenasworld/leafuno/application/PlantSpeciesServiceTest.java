package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.validation.PlantSpeciesValidatorService;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests initialization and reads of the single active species catalogue. */
class PlantSpeciesServiceTest {

    @Test
    void returnsActiveSpeciesAndDoesNotMergeBundledSpeciesAfterInitialization() {
        PlantSpecies bundled = species("bundled");
        PlantSpecies userDefined = species("custom");
        PlantSpeciesService service = new PlantSpeciesService(
                new FakeDefaultSpeciesRepository(List.of(bundled)),
                new FakeActiveSpeciesRepository(List.of(userDefined)),
                mock(PlantRepository.class), new PlantSpeciesValidatorService());

        assertEquals(List.of(userDefined), service.getAllSpecies());
        assertTrue(service.findSpeciesById("bundled").isEmpty());
        assertEquals(Optional.of(userDefined), service.findSpeciesById("custom"));
        assertTrue(service.findSpeciesById("unknown").isEmpty());
    }

    @Test
    void combinesWarningsFromBothCatalogues() {
        ApplicationWarning bundledWarning = new ApplicationWarning(UserCode.CATALOG_NOT_FOUND);
        ApplicationWarning userWarning = new ApplicationWarning(UserCode.CATALOG_READ_FAILED);
        PlantSpeciesService service = new PlantSpeciesService(
                new FakeDefaultSpeciesRepository(List.of(), List.of(bundledWarning)),
                new FakeActiveSpeciesRepository(List.of(), List.of(userWarning)),
                mock(PlantRepository.class), new PlantSpeciesValidatorService());

        assertEquals(List.of(bundledWarning, userWarning), service.getWarnings());
    }

    private static PlantSpecies species(String id) {
        PlantSpecies species = new PlantSpecies();
        species.setSpeciesId(id);
        return species;
    }

    private static class FakeDefaultSpeciesRepository implements PlantSpeciesDefaultRepository {
        private final List<PlantSpecies> species;
        private final List<ApplicationWarning> warnings;

        private FakeDefaultSpeciesRepository(List<PlantSpecies> species) {
            this(species, List.of());
        }

        private FakeDefaultSpeciesRepository(List<PlantSpecies> species, List<ApplicationWarning> warnings) {
            this.species = species;
            this.warnings = warnings;
        }

        @Override public List<PlantSpecies> findAllSpecies() { return species; }
        @Override public Optional<PlantSpecies> findSpeciesById(String id) {
            return species.stream().filter(item -> item.getSpeciesId().equals(id)).findFirst();
        }
        @Override public List<ApplicationWarning> getWarnings() {
            return warnings;
        }
    }

    private static final class FakeActiveSpeciesRepository extends FakeDefaultSpeciesRepository
            implements PlantSpeciesRepository {
        private FakeActiveSpeciesRepository(List<PlantSpecies> species) {
            super(species);
        }

        private FakeActiveSpeciesRepository(List<PlantSpecies> species, List<ApplicationWarning> warnings) {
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
        @Override public void replaceAllSpecies(List<PlantSpecies> replacement) { }
    }
}

