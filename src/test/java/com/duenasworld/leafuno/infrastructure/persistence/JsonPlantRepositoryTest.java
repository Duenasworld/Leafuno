package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Plant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks JSON persistence and lookup behavior for individual plants. */
class JsonPlantRepositoryTest {

    @TempDir
    File tempDirectory;

    @Test
    void savesAndReloadsEveryPlantFieldFromPlantFile() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archiveFolder);
        Plant expected = completePlant("plant-1", "Moni");

        assertTrue(repository.addPlant(expected).isEmpty());
        assertTrue(new File(dataFolder, "plant.json").isFile());
        assertFalse(new File(dataFolder, "location.json").exists());

        JsonPlantRepository restarted = repository(dataFolder, archiveFolder);
        assertTrue(restarted.load().isEmpty());
        Plant actual = restarted.findPlantById("plant-1").orElseThrow();

        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getPersonalName(), actual.getPersonalName());
        assertEquals(expected.getPlantSpeciesId(), actual.getPlantSpeciesId());
        assertEquals(expected.getLocationId(), actual.getLocationId());
        assertEquals(expected.getLastWateredDate(), actual.getLastWateredDate());
        assertEquals(expected.getPlantNotes(), actual.getPlantNotes());
        assertEquals(expected.getCreationDateTime(), actual.getCreationDateTime());
        assertEquals(expected.getChangeDateTime(), actual.getChangeDateTime());
        assertEquals(expected.getCreatedBy(), actual.getCreatedBy());
        assertEquals(expected.getUpdatedBy(), actual.getUpdatedBy());
        assertTrue(restarted.findPlantById("unknown").isEmpty());
    }

    @Test
    void preservesLoadedPlantsWhenAddingAfterRestart() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        assertTrue(repository(dataFolder, archiveFolder).addPlant(plant("plant-1", "Moni")).isEmpty());

        JsonPlantRepository restarted = repository(dataFolder, archiveFolder);
        assertTrue(restarted.load().isEmpty());
        assertTrue(restarted.addPlant(plant("plant-2", "Pilea")).isEmpty());

        JsonPlantRepository reloaded = repository(dataFolder, archiveFolder);
        assertTrue(reloaded.load().isEmpty());
        assertEquals(2, reloaded.findAllPlants().size());
        assertEquals("Moni", reloaded.findPlantById("plant-1").orElseThrow().getPersonalName());
        assertEquals("Pilea", reloaded.findPlantById("plant-2").orElseThrow().getPersonalName());
        assertTrue(reloaded.load().isEmpty());
        assertEquals(2, reloaded.findAllPlants().size());
    }

    @Test
    void reportsSaveFailureWithoutAddingPlantToMemory() throws Exception {
        File dataPathThatIsAFile = new File(tempDirectory, "occupied-path");
        try (FileWriter writer = new FileWriter(dataPathThatIsAFile, StandardCharsets.UTF_8)) {
            writer.write("occupied");
        }
        JsonPlantRepository repository = repository(dataPathThatIsAFile, new File(tempDirectory, "archive"));

        var messages = repository.addPlant(plant("plant-3", "Pilea"));

        assertEquals(1, messages.size());
        assertEquals(UserCode.FOLDER_IS_FILE, messages.getFirst().getErrorCode());
        assertTrue(repository.findAllPlants().isEmpty());
    }

    private JsonPlantRepository repository(File dataFolder, File archiveFolder) {
        return new JsonPlantRepository(dataFolder, archiveFolder, new ObjectMapper());
    }

    private Plant plant(String id, String name) {
        Plant plant = new Plant();
        plant.setId(id);
        plant.setPersonalName(name);
        return plant;
    }

    private Plant completePlant(String id, String name) {
        Plant plant = plant(id, name);
        plant.setPlantSpeciesId("monstera_deliciosa");
        plant.setLocationId("location-1");
        plant.setLastWateredDate(LocalDate.of(2026, 11, 25));
        plant.setPlantNotes("Blätter beobachten – bei Bedarf giessen.");
        plant.setCreationDateTime(LocalDateTime.of(2026, 11, 20, 10, 15));
        plant.setChangeDateTime(LocalDateTime.of(2026, 11, 21, 11, 30));
        plant.setCreatedBy("Patricia");
        plant.setUpdatedBy("Kollege");
        return plant;
    }
}
