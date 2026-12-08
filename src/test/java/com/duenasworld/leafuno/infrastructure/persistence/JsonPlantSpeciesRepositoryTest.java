package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import com.duenasworld.leafuno.domain.model.PlantSpeciesSource;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that catalogue loading keeps valid species and reports non-fatal catalogue problems.
 *
 * @author Patricia Lüthi
 */
class JsonPlantSpeciesRepositoryTest {

    @Test
    void loadsAllSpeciesFromValidCatalogue() {
        JsonPlantSpeciesDefaultRepository repository = repository("/catalog-tests/catalog-valid.json");

        List<PlantSpecies> species = repository.findAllSpecies();

        assertEquals(1, species.size());
        assertEquals("test_species", species.getFirst().getId());
        assertEquals(
                LocalDateTime.parse("2026-12-01T12:00:00"),
                species.getFirst().getCreationDateTime()
        );
        assertEquals(
                LocalDateTime.parse("2026-12-01T12:00:00"),
                species.getFirst().getModificationDateTime()
        );
        assertEquals("System", species.getFirst().getCreatedBy());
        assertEquals("", species.getFirst().getUpdatedBy());
        List<PlantSpeciesSource> sources = species.getFirst().getSources();
        assertEquals(1, sources.size());
        assertEquals("Testquelle", sources.getFirst().getName());
        assertEquals("https://example.org/plants", sources.getFirst().getUrl());
        assertTrue(repository.getMessages().isEmpty());
    }

    @Test
    void reportsMissingCatalogueWithoutThrowing() {
        JsonPlantSpeciesDefaultRepository repository = repository("/catalog-tests/catalog-missing.json");

        assertTrue(repository.findAllSpecies().isEmpty());
        assertEquals(1, repository.getMessages().size());
        assertEquals(UserCode.CATALOG_NOT_FOUND, repository.getMessages().getFirst().getErrorCode());
    }

    @Test
    void reportsMalformedJsonWithoutThrowing() {
        JsonPlantSpeciesDefaultRepository repository = repository("/catalog-tests/catalog-invalid-json.json");

        assertTrue(repository.findAllSpecies().isEmpty());
        assertEquals(1, repository.getMessages().size());
        assertEquals(UserCode.CATALOG_JSON_INVALID, repository.getMessages().getFirst().getErrorCode());
    }

    @Test
    void skipsInvalidSpeciesAndKeepsValidSpecies() {
        JsonPlantSpeciesDefaultRepository repository = repository(
                "/catalog-tests/catalog-one-invalid-species.json"
        );

        List<PlantSpecies> species = repository.findAllSpecies();
        List<UserMessage> messages = repository.getMessages();

        assertEquals(1, species.size());
        assertEquals("valid_species", species.getFirst().getId());
        assertEquals("Testquelle", species.getFirst().getSources().getFirst().getName());
        assertEquals(1, messages.size());
        assertEquals(UserMessage.Type.WARNING, messages.getFirst().getType());
        assertEquals(UserCode.SPECIES_ENTRY_INVALID, messages.getFirst().getErrorCode());
        assertEquals("invalid_species", messages.getFirst().getAdditionalInformation());
    }

    @Test
    void reportsInvalidCatalogueStructureWithoutThrowing() {
        JsonPlantSpeciesDefaultRepository repository = repository(
                "/catalog-tests/catalog-invalid-structure.json"
        );

        assertTrue(repository.findAllSpecies().isEmpty());
        assertFalse(repository.getMessages().isEmpty());
        assertEquals(UserCode.CATALOG_STRUCTURE_INVALID, repository.getMessages().getFirst().getErrorCode());
    }

    private JsonPlantSpeciesDefaultRepository repository(String resourceLocation) {
        return new JsonPlantSpeciesDefaultRepository(resourceLocation, new ObjectMapper());
    }
}
