package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that catalogue loading keeps valid species and reports non-fatal catalogue problems.
 *
 * @author Patricia Lüthi
 */
class JsonPlantRepositoryTest {

    @Test
    void loadsAllSpeciesFromValidCatalogue() {
        JsonPlantRepository repository = new JsonPlantRepository("/catalog-tests/catalog-valid.json");

        List<PlantSpecies> species = repository.findAllSpecies();

        assertEquals(1, species.size());
        assertEquals("test_species", species.getFirst().getId());
        assertTrue(repository.getMessages().isEmpty());
    }

    @Test
    void reportsMissingCatalogueWithoutThrowing() {
        JsonPlantRepository repository = new JsonPlantRepository("/catalog-tests/catalog-missing.json");

        assertTrue(repository.findAllSpecies().isEmpty());
        assertEquals(1, repository.getMessages().size());
        assertEquals(UserCode.CATALOG_NOT_FOUND, repository.getMessages().getFirst().getErrorCode());
    }

    @Test
    void reportsMalformedJsonWithoutThrowing() {
        JsonPlantRepository repository = new JsonPlantRepository("/catalog-tests/catalog-invalid-json.json");

        assertTrue(repository.findAllSpecies().isEmpty());
        assertEquals(1, repository.getMessages().size());
        assertEquals(UserCode.CATALOG_JSON_INVALID, repository.getMessages().getFirst().getErrorCode());
    }

    @Test
    void skipsInvalidSpeciesAndKeepsValidSpecies() {
        JsonPlantRepository repository = new JsonPlantRepository(
                "/catalog-tests/catalog-one-invalid-species.json"
        );

        List<PlantSpecies> species = repository.findAllSpecies();
        List<UserMessage> messages = repository.getMessages();

        assertEquals(1, species.size());
        assertEquals("valid_species", species.getFirst().getId());
        assertEquals(1, messages.size());
        assertEquals(UserMessage.Type.WARNING, messages.getFirst().getType());
        assertEquals(UserCode.SPECIES_ENTRY_INVALID, messages.getFirst().getErrorCode());
        assertEquals("invalid_species", messages.getFirst().getAdditionalInformation());
    }

    @Test
    void reportsInvalidCatalogueStructureWithoutThrowing() {
        JsonPlantRepository repository = new JsonPlantRepository(
                "/catalog-tests/catalog-invalid-structure.json"
        );

        assertTrue(repository.findAllSpecies().isEmpty());
        assertFalse(repository.getMessages().isEmpty());
        assertEquals(UserCode.CATALOG_STRUCTURE_INVALID, repository.getMessages().getFirst().getErrorCode());
    }
}
