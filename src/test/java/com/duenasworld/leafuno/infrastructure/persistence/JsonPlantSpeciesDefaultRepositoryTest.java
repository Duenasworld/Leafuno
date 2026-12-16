package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.model.HumidityLevel;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import com.duenasworld.leafuno.domain.model.PlantSpeciesSource;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Verifies that catalogue loading keeps valid species and reports non-fatal catalogue problems.
 *
 * @author Patricia Lüthi
 */
class JsonPlantSpeciesDefaultRepositoryTest {

    @Test
    void loadsAllSpeciesFromValidCatalogue() {
        JsonPlantSpeciesDefaultRepository repository = repository("/catalog-tests/catalog-valid.json");

        List<PlantSpecies> species = repository.findAllSpecies();

        assertEquals(1, species.size());
        assertEquals("test_species", species.getFirst().getSpeciesId());
        assertEquals(
                LocalDateTime.parse("2026-12-01T12:00:00"),
                species.getFirst().getCreationDateTime()
        );
        assertEquals(
                LocalDateTime.parse("2026-12-01T12:00:00"),
                species.getFirst().getUpdateDateTime()
        );
        assertEquals("System", species.getFirst().getCreatedBy());
        assertEquals("", species.getFirst().getUpdatedBy());
        List<PlantSpeciesSource> sources = species.getFirst().getSources();
        assertEquals(1, sources.size());
        assertEquals("Testquelle", sources.getFirst().getName());
        assertEquals("https://example.org/plants", sources.getFirst().getUrl());
        assertTrue(repository.getWarnings().isEmpty());
    }

    @Test
    void reportsMissingCatalogueWithoutThrowing() {
        JsonPlantSpeciesDefaultRepository repository = repository("/catalog-tests/catalog-missing.json");

        assertTrue(repository.findAllSpecies().isEmpty());
        assertEquals(1, repository.getWarnings().size());
        assertEquals(UserCode.CATALOG_NOT_FOUND, repository.getWarnings().getFirst().code());
    }

    @Test
    void reportsMalformedJsonWithoutThrowing() {
        JsonPlantSpeciesDefaultRepository repository = repository("/catalog-tests/catalog-invalid-json.json");

        assertTrue(repository.findAllSpecies().isEmpty());
        assertEquals(1, repository.getWarnings().size());
        assertEquals(UserCode.CATALOG_JSON_INVALID, repository.getWarnings().getFirst().code());
    }

    @Test
    void skipsInvalidSpeciesAndKeepsValidSpecies() {
        JsonPlantSpeciesDefaultRepository repository = repository(
                "/catalog-tests/catalog-one-invalid-species.json"
        );

        List<PlantSpecies> species = repository.findAllSpecies();
        List<ApplicationWarning> warnings = repository.getWarnings();

        assertEquals(1, species.size());
        assertEquals("valid_species", species.getFirst().getSpeciesId());
        assertEquals("Testquelle", species.getFirst().getSources().getFirst().getName());
        assertEquals(1, warnings.size());
        assertEquals(UserCode.SPECIES_ENTRY_INVALID, warnings.getFirst().code());
        assertEquals("invalid_species", warnings.getFirst().context());
    }

    @Test
    void reportsInvalidCatalogueStructureWithoutThrowing() {
        JsonPlantSpeciesDefaultRepository repository = repository(
                "/catalog-tests/catalog-invalid-structure.json"
        );

        assertTrue(repository.findAllSpecies().isEmpty());
        assertFalse(repository.getWarnings().isEmpty());
        assertEquals(UserCode.CATALOG_STRUCTURE_INVALID, repository.getWarnings().getFirst().code());
    }

    @Test
    void findsSpeciesByIdAndReturnsEmptyForUnknownId() {
        JsonPlantSpeciesDefaultRepository repository = repository("/catalog-tests/catalog-valid.json");

        assertTrue(repository.findSpeciesById("test_species").isPresent());
        assertTrue(repository.findSpeciesById("unknown_species").isEmpty());
    }

    @Test
    void treatsEmptyCatalogContentAsInvalidJsonWithoutCrashing() {
        JsonPlantSpeciesDefaultRepository repository = repository("/catalog-tests/catalog-empty.json");

        assertTrue(repository.findAllSpecies().isEmpty());
        assertEquals(UserCode.CATALOG_JSON_INVALID, repository.getWarnings().getFirst().code());
    }

    @Test
    void returnsImmutableSpeciesAndWarningLists() {
        JsonPlantSpeciesDefaultRepository repository = repository("/catalog-tests/catalog-valid.json");

        assertThrows(UnsupportedOperationException.class,
                () -> repository.findAllSpecies().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> repository.getWarnings().add(new ApplicationWarning(UserCode.CATALOG_NOT_FOUND)));
    }

    @Test
    void normalizesLegacyFieldCollisionsAndOptionalSynonyms() {
        JsonPlantSpeciesDefaultRepository repository = repository(
                "/catalog-tests/catalog-normalization-branches.json");

        assertEquals(2, repository.findAllSpecies().size());
        PlantSpecies legacy = repository.findSpeciesById("legacy-id").orElseThrow();
        assertEquals(HumidityLevel.MODERATE, legacy.getHumidityLevel());
        assertEquals(List.of("Legacy synonym", "Object synonym"), legacy.getSynonyms().stream()
                .map(com.duenasworld.leafuno.domain.model.PlantSpeciesSynonyms::getName).toList());

        PlantSpecies current = repository.findSpeciesById("current-id").orElseThrow();
        assertEquals(LightLevel.DIRECT_SUN, current.getLightLevel());
        assertEquals(TemperatureLevel.WARM, current.getTemperatureLevel());
        assertEquals(HumidityLevel.LOW, current.getHumidityLevel());
        assertEquals(UserCode.SPECIES_ENTRY_INVALID, repository.getWarnings().getFirst().code());
        assertEquals("unbekannt", repository.getWarnings().getFirst().context());
    }
    private JsonPlantSpeciesDefaultRepository repository(String resourceLocation) {
        return new JsonPlantSpeciesDefaultRepository(resourceLocation, new ObjectMapper());
    }
}

