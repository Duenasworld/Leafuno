package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.HumidityLevel;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import com.duenasworld.leafuno.domain.model.PlantSpeciesSource;
import com.duenasworld.leafuno.domain.model.PlantSpeciesSynonyms;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonPlantSpeciesActiveRepositoryTest {

    @TempDir
    Path temporaryFolder;

    private JsonPlantSpeciesRepository repository;

    @BeforeEach
    void createRepository() {
        repository = new JsonPlantSpeciesRepository(
                temporaryFolder.toFile(),
                temporaryFolder.resolve("archive").toFile(),
                new ObjectMapper()
        );
    }

    @Test
    void startsWithAnEmptyCatalogWhenNoDefaultsAreProvided() {
        repository.loadOrInitialize(List.of());

        assertTrue(repository.findAllSpecies().isEmpty());
        assertTrue(repository.findSpeciesById("custom-species").isEmpty());
    }

    @Test
    void copiesDefaultSpeciesOnlyWhenTheActiveFileIsMissing() {
        PlantSpecies defaultSpecies = species("default-id", "Bogenhanf", "Dracaena trifasciata");
        repository.loadOrInitialize(List.of(defaultSpecies));
        repository.replaceAllSpecies(List.of(species("user-id", "Monstera", "Monstera deliciosa")));

        JsonPlantSpeciesRepository restarted = new JsonPlantSpeciesRepository(
                temporaryFolder.toFile(), temporaryFolder.resolve("archive").toFile(), new ObjectMapper());
        LoadResult<PlantSpecies> result = restarted.loadOrInitialize(List.of(defaultSpecies));

        assertEquals("user-id", result.items().getFirst().getSpeciesId());
        assertTrue(result.warnings().isEmpty());
    }

    @Test
    void persistsAndReloadsAllSpeciesGuidanceAndSourceFields() {
        PlantSpecies expected = species("species-full", "Bogenhanf", "Dracaena trifasciata");
        PlantSpeciesSynonyms synonym =
                new PlantSpeciesSynonyms();
        synonym.setName("Sansevieria trifasciata");
        PlantSpeciesSource source =
                new PlantSpeciesSource();
        source.setName("Reference");
        source.setUrl("https://example.org/species");
        expected.setSynonyms(List.of(synonym));
        expected.setFamily("Asparagaceae");
        expected.setLightLevel(LightLevel.BRIGHT);
        expected.setTemperatureLevel(TemperatureLevel.NORMAL);
        expected.setHumidityLevel(HumidityLevel.MODERATE);
        expected.setBaseIntervalDays(14);
        expected.setIdealLocationDetail("Bright indirect light");
        expected.setPreferredTemperatureRange("18–26 °C");
        expected.setWateringIntervalPractice("Let the soil dry slightly");
        expected.setWateringCheckAlternative("Check the top soil");
        expected.setDescription("An indoor plant");
        expected.setCareNote("Avoid waterlogging");
        expected.setCreationDateTime(LocalDateTime.of(2026, 11, 20, 10, 15));
        expected.setUpdateDateTime(LocalDateTime.of(2026, 11, 22, 11, 30));
        expected.setCreatedBy("Patricia");
        expected.setUpdatedBy("Patricia");
        expected.setSources(List.of(source));

        repository.addPlantSpecies(expected);
        JsonPlantSpeciesRepository reloaded = new JsonPlantSpeciesRepository(
                temporaryFolder.toFile(), temporaryFolder.resolve("archive").toFile(), new ObjectMapper());
        PlantSpecies actual = reloaded.loadOrInitialize(List.of()).items().getFirst();

        assertEquals(expected.getSpeciesId(), actual.getSpeciesId());
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getBotanicalName(), actual.getBotanicalName());
        assertEquals("Sansevieria trifasciata", actual.getSynonyms().getFirst().getName());
        assertEquals(expected.getFamily(), actual.getFamily());
        assertEquals(expected.getLightLevel(), actual.getLightLevel());
        assertEquals(expected.getTemperatureLevel(), actual.getTemperatureLevel());
        assertEquals(expected.getHumidityLevel(), actual.getHumidityLevel());
        assertEquals(expected.getBaseIntervalDays(), actual.getBaseIntervalDays());
        assertEquals(expected.getIdealLocationDetail(), actual.getIdealLocationDetail());
        assertEquals(expected.getPreferredTemperatureRange(), actual.getPreferredTemperatureRange());
        assertEquals(expected.getWateringIntervalPractice(), actual.getWateringIntervalPractice());
        assertEquals(expected.getWateringCheckAlternative(), actual.getWateringCheckAlternative());
        assertEquals(expected.getDescription(), actual.getDescription());
        assertEquals(expected.getCareNote(), actual.getCareNote());
        assertEquals(expected.getCreationDateTime(), actual.getCreationDateTime());
        assertEquals(expected.getUpdateDateTime(), actual.getUpdateDateTime());
        assertEquals(expected.getCreatedBy(), actual.getCreatedBy());
        assertEquals(expected.getUpdatedBy(), actual.getUpdatedBy());
        assertEquals("Reference", actual.getSources().getFirst().getName());
        assertEquals("https://example.org/species", actual.getSources().getFirst().getUrl());
    }
    @Test
    void addsSpeciesToTheActiveCatalog() {
        repository.loadOrInitialize(List.of());
        PlantSpecies species = species("custom-species", "Bogenhanf", "Dracaena trifasciata");

        List<ApplicationWarning> warnings = repository.addPlantSpecies(species);

        assertTrue(warnings.isEmpty());
        assertEquals(List.of(species), repository.findAllSpecies());
        assertEquals(species, repository.findSpeciesById("custom-species").orElseThrow());
    }

    @Test
    void rejectsDuplicateBotanicalNameIgnoringCaseAndRepeatedWhitespace() {
        repository.loadOrInitialize(List.of());
        repository.addPlantSpecies(species("species-1", "Bogenhanf", " Dracaena   trifasciata "));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> repository.addPlantSpecies(species("species-2", "Sansevieria", "dracaena TRIFASCIATA")));

        assertEquals(UserCode.PLANT_SPECIES_NAME_ALREADY_USED, exception.getErrorCodes().getFirst());
        assertEquals(1, repository.findAllSpecies().size());
    }

    @Test
    void treatsNullBotanicalNameAsEmptyOnlyForDuplicateComparison() {
        repository.loadOrInitialize(List.of());
        PlantSpecies first = species("species-1", "First", null);
        repository.addPlantSpecies(first);

        ConflictException exception = assertThrows(ConflictException.class,
                () -> repository.addPlantSpecies(species("species-2", "Second", "")));

        assertEquals(UserCode.PLANT_SPECIES_NAME_ALREADY_USED, exception.getErrorCodes().getFirst());
        assertEquals(1, repository.findAllSpecies().size());
    }

    @Test
    void updatesSpeciesAndRejectsDuplicateOrMissingIds() {
        repository.loadOrInitialize(List.of());
        PlantSpecies first = species("species-1", "Bogenhanf", "Dracaena trifasciata");
        PlantSpecies second = species("species-2", "Monstera", "Monstera deliciosa");
        repository.addPlantSpecies(first);
        repository.addPlantSpecies(second);

        PlantSpecies updated = species("species-2", "Monstera adansonii", "Monstera adansonii");
        assertTrue(repository.updatePlantSpecies(updated).isEmpty());
        assertEquals("Monstera adansonii", repository.findSpeciesById("species-2").orElseThrow().getName());

        ConflictException duplicate = assertThrows(ConflictException.class,
                () -> repository.updatePlantSpecies(species("species-2", "Other", "Dracaena trifasciata")));
        assertEquals(UserCode.PLANT_SPECIES_NAME_ALREADY_USED, duplicate.getErrorCodes().getFirst());

        NotFoundException missing = assertThrows(NotFoundException.class,
                () -> repository.updatePlantSpecies(species("missing", "Other", "Other species")));
        assertEquals(UserCode.PLANT_SPECIES_NOT_FOUND, missing.getErrorCodes().getFirst());
    }

    @Test
    void deletesSpeciesAndReportsWhenItDoesNotExist() {
        repository.loadOrInitialize(List.of());
        PlantSpecies existing = species("species-1", "Bogenhanf", "Dracaena trifasciata");
        repository.addPlantSpecies(existing);

        assertTrue(repository.deletePlantSpecies(existing).isEmpty());
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> repository.deletePlantSpecies(existing));

        assertEquals(UserCode.PLANT_SPECIES_NOT_FOUND, exception.getErrorCodes().getFirst());
        assertTrue(repository.findAllSpecies().isEmpty());
    }

    @Test
    void exposesWarningWhenTheActiveCatalogIsDamaged() throws Exception {
        Files.writeString(temporaryFolder.resolve("species.json"), "[");

        LoadResult<PlantSpecies> result = repository.loadOrInitialize(
                List.of(species("default-id", "Bogenhanf", "Dracaena trifasciata")));

        assertTrue(result.items().isEmpty());
        assertEquals(UserCode.FILE_LOAD_ERROR_SOURCE_DAMAGED, result.warnings().getFirst().code());
        assertEquals(result.warnings(), repository.getWarnings());
    }

    private PlantSpecies species(String id, String name, String botanicalName) {
        PlantSpecies species = new PlantSpecies();
        species.setSpeciesId(id);
        species.setName(name);
        species.setBotanicalName(botanicalName);
        return species;
    }
}


