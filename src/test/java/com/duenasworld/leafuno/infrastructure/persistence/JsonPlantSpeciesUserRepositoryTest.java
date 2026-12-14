package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonPlantSpeciesUserRepositoryTest {
    private final JsonPlantSpeciesUserRepository repository = new JsonPlantSpeciesUserRepository();
    private final PlantSpecies species = new PlantSpecies();

    @Test
    void placeholderReadsReturnEmptyCollections() {
        assertTrue(repository.findAllSpecies().isEmpty());
        assertTrue(repository.findSpeciesById("custom").isEmpty());
        assertTrue(repository.getWarnings().isEmpty());
    }

    @Test
    void placeholderWriteOperationsFailExplicitly() {
        assertThrows(UnsupportedOperationException.class, () -> repository.addPlantSpecies(species));
        assertThrows(UnsupportedOperationException.class, () -> repository.updatePlantSpecies(species));
        assertThrows(UnsupportedOperationException.class, () -> repository.deletePlantSpecies(species));
    }
}
