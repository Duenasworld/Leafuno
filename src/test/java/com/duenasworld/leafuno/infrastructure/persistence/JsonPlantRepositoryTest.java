package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Plant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks JSON persistence and lookup behavior for individual plants. */
class JsonPlantRepositoryTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);
    private static final Clock TEST_CLOCK = Clock.fixed(
            TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);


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

    @Test
    void rejectsDuplicatePlantKeyIgnoringNameCaseAndOuterWhitespace() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archiveFolder);
        Plant first = completePlant("duplicate-1", "Moni");
        Plant duplicate = completePlant("duplicate-2", "  moni  ");

        assertTrue(repository.addPlant(first).isEmpty());
        var messages = repository.addPlant(duplicate);

        assertEquals(1, messages.size());
        assertEquals(UserCode.PLANT_NAME_ALREADY_USED, messages.getFirst().getErrorCode());
        assertEquals(List.of(first), repository.findAllPlants());
    }

    @Test
    void updatesPlantAndPersistsUpdatedFieldsAndOriginalMetadata() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archiveFolder);
        Plant original = completePlant("plant-update", "Old name");
        assertTrue(repository.addPlant(original).isEmpty());
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                "plant-update", "New name", "pothos", "location-2",
                LocalDate.of(2026, 12, 3), "Updated note", "Patricia");

        CRUDResult<Plant> result = repository.updatePlant(original, input);

        assertTrue(result.userMessages().isEmpty());
        assertNotSame(original, result.entity());
        assertEquals("Old name", original.getPersonalName());
        assertEquals("New name", result.entity().getPersonalName());
        assertEquals("pothos", result.entity().getPlantSpeciesId());
        assertEquals("location-2", result.entity().getLocationId());
        assertEquals(input.lastWateredDate(), result.entity().getLastWateredDate());
        assertEquals("Updated note", result.entity().getPlantNotes());
        assertEquals(original.getCreationDateTime(), result.entity().getCreationDateTime());
        assertEquals(original.getCreatedBy(), result.entity().getCreatedBy());
        assertEquals(input.updatedBy(), result.entity().getUpdatedBy());
        assertTrue(result.entity().getChangeDateTime().isAfter(original.getChangeDateTime()));

        JsonPlantRepository restarted = repository(dataFolder, archiveFolder);
        assertTrue(restarted.load().isEmpty());
        Plant reloaded = restarted.findPlantById("plant-update").orElseThrow();
        assertEquals("New name", reloaded.getPersonalName());
        assertEquals("pothos", reloaded.getPlantSpeciesId());
        assertEquals("location-2", reloaded.getLocationId());
        assertEquals(input.lastWateredDate(), reloaded.getLastWateredDate());
        assertEquals("Updated note", reloaded.getPlantNotes());
        assertEquals(original.getCreationDateTime(), reloaded.getCreationDateTime());
        assertEquals(original.getCreatedBy(), reloaded.getCreatedBy());
        assertEquals(input.updatedBy(), reloaded.getUpdatedBy());
    }

    @Test
    void clearsPlantNotesWhenFullUpdateContainsEmptyNotes() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archiveFolder);
        Plant original = completePlant("plant-empty-update", "Moni");
        assertTrue(repository.addPlant(original).isEmpty());
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                original.getId(), "Moni", "monstera_deliciosa", "location-1",
                original.getLastWateredDate(), "", "Patricia");

        CRUDResult<Plant> result = repository.updatePlant(original, input);

        assertTrue(result.userMessages().isEmpty());
        assertEquals("Moni", result.entity().getPersonalName());
        assertEquals("monstera_deliciosa", result.entity().getPlantSpeciesId());
        assertEquals("location-1", result.entity().getLocationId());
        assertEquals(LocalDate.of(2026, 11, 25), result.entity().getLastWateredDate());
        assertEquals("", result.entity().getPlantNotes());

        JsonPlantRepository restarted = repository(dataFolder, archiveFolder);
        assertTrue(restarted.load().isEmpty());
        Plant reloaded = restarted.findPlantById(original.getId()).orElseThrow();
        assertEquals("Moni", reloaded.getPersonalName());
        assertEquals("monstera_deliciosa", reloaded.getPlantSpeciesId());
        assertEquals("location-1", reloaded.getLocationId());
        assertEquals(LocalDate.of(2026, 11, 25), reloaded.getLastWateredDate());
        assertEquals("", reloaded.getPlantNotes());
    }

    @Test
    void updatesWateringDateForSamePlantWithoutTreatingItAsDuplicate() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archiveFolder);
        Plant original = completePlant("plant-watered", "Moni");
        assertTrue(repository.addPlant(original).isEmpty());
        LocalDate wateredDate = TODAY.minusDays(1);
        PlantWateringConfirmationInput input = new PlantWateringConfirmationInput(
                original.getId(), "Patricia", Optional.of(wateredDate));

        CRUDResult<Plant> result = repository.updatePlantWateringDate(original, input);

        assertTrue(result.userMessages().isEmpty());
        assertNotSame(original, result.entity());
        assertEquals(original.getId(), result.entity().getId());
        assertEquals(wateredDate, result.entity().getLastWateredDate());
        assertEquals(original.getPersonalName(), result.entity().getPersonalName());
        assertEquals(original.getPlantSpeciesId(), result.entity().getPlantSpeciesId());
        assertEquals(original.getLocationId(), result.entity().getLocationId());
        assertEquals(original.getPlantNotes(), result.entity().getPlantNotes());
        assertEquals("Patricia", result.entity().getUpdatedBy());

        JsonPlantRepository restarted = repository(dataFolder, archiveFolder);
        assertTrue(restarted.load().isEmpty());
        Plant reloaded = restarted.findPlantById(original.getId()).orElseThrow();
        assertEquals(wateredDate, reloaded.getLastWateredDate());
        assertEquals("Moni", reloaded.getPersonalName());
    }

    @Test
    void defaultsWateringDateToTodayWhenInputDateIsEmpty() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archiveFolder);
        Plant original = completePlant("plant-watered-today", "Pilea");
        assertTrue(repository.addPlant(original).isEmpty());
        PlantWateringConfirmationInput input = new PlantWateringConfirmationInput(
                original.getId(), "Patricia", Optional.empty());

        CRUDResult<Plant> result = repository.updatePlantWateringDate(original, input);

        assertTrue(result.userMessages().isEmpty());
        assertEquals(TODAY, result.entity().getLastWateredDate());
        assertEquals("plant-watered-today", result.entity().getId());
    }

    @Test
    void keepsOriginalWateringDateWhenSavingWateringUpdateFails() throws Exception {
        File dataFolder = new File(tempDirectory, "data");
        File archivePath = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archivePath);
        Plant original = completePlant("plant-watering-failure", "Moni");
        assertTrue(repository.addPlant(original).isEmpty());
        LocalDate originalDate = original.getLastWateredDate();

        assertTrue(archivePath.delete());
        try (FileWriter writer = new FileWriter(archivePath, StandardCharsets.UTF_8)) {
            writer.write("archive path is a file");
        }
        PlantWateringConfirmationInput input = new PlantWateringConfirmationInput(
                original.getId(), "Patricia", Optional.of(originalDate.plusDays(1)));

        CRUDResult<Plant> result = repository.updatePlantWateringDate(original, input);

        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.FOLDER_IS_FILE, result.userMessages().getFirst().getErrorCode());
        assertSame(original, result.entity());
        assertEquals(originalDate, repository.findPlantById(original.getId()).orElseThrow().getLastWateredDate());

        JsonPlantRepository restarted = repository(dataFolder, archivePath);
        assertTrue(restarted.load().isEmpty());
        assertEquals(originalDate, restarted.findPlantById(original.getId()).orElseThrow().getLastWateredDate());
    }

    @Test
    void keepsPlantInMemoryAndOnDiskWhenUpdateSaveFails() throws Exception {
        File dataFolder = new File(tempDirectory, "data");
        File archivePath = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archivePath);
        Plant original = completePlant("plant-update-failure", "Original name");
        assertTrue(repository.addPlant(original).isEmpty());

        assertTrue(archivePath.delete());
        try (FileWriter writer = new FileWriter(archivePath, StandardCharsets.UTF_8)) {
            writer.write("archive path is a file");
        }
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                "plant-update-failure", "Changed name", "pothos", "location-2",
                LocalDate.of(2026, 12, 3), "Changed note", "Patricia");

        CRUDResult<Plant> result = repository.updatePlant(original, input);

        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.FOLDER_IS_FILE, result.userMessages().getFirst().getErrorCode());
        assertSame(original, result.entity());
        assertEquals("Original name", repository.findPlantById("plant-update-failure")
                .orElseThrow().getPersonalName());

        JsonPlantRepository restarted = repository(dataFolder, archivePath);
        assertTrue(restarted.load().isEmpty());
        assertEquals("Original name", restarted.findPlantById("plant-update-failure")
                .orElseThrow().getPersonalName());
    }

    @Test
    void rejectsUpdateThatWouldDuplicateAnotherPlant() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archiveFolder);
        Plant first = completePlant("duplicate-update-1", "Moni");
        Plant second = completePlant("duplicate-update-2", "Pilea");
        assertTrue(repository.addPlant(first).isEmpty());
        assertTrue(repository.addPlant(second).isEmpty());
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                second.getId(), " moni ", first.getPlantSpeciesId(), first.getLocationId(),
                second.getLastWateredDate(), second.getPlantNotes(), "Patricia");

        CRUDResult<Plant> result = repository.updatePlant(second, input);

        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.PLANT_NAME_ALREADY_USED, result.userMessages().getFirst().getErrorCode());
        assertEquals("Moni", repository.findPlantById(first.getId()).orElseThrow().getPersonalName());
        assertEquals("Pilea", repository.findPlantById(second.getId()).orElseThrow().getPersonalName());
    }

    @Test
    void deletesPlantAndPersistsDeletion() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archiveFolder);
        Plant plant = completePlant("plant-delete", "Moni");
        assertTrue(repository.addPlant(plant).isEmpty());

        CRUDResult<Plant> result = repository.deletePlant(plant, "Patricia");

        assertTrue(result.userMessages().isEmpty());
        assertNull(result.entity());
        assertTrue(repository.findAllPlants().isEmpty());
        JsonPlantRepository restarted = repository(dataFolder, archiveFolder);
        assertTrue(restarted.load().isEmpty());
        assertTrue(restarted.findAllPlants().isEmpty());
    }

    @Test
    void keepsPlantInMemoryAndOnDiskWhenDeleteSaveFails() throws Exception {
        File dataFolder = new File(tempDirectory, "data");
        File archivePath = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(dataFolder, archivePath);
        Plant plant = completePlant("plant-delete-failure", "Moni");
        assertTrue(repository.addPlant(plant).isEmpty());

        assertTrue(archivePath.delete());
        try (FileWriter writer = new FileWriter(archivePath, StandardCharsets.UTF_8)) {
            writer.write("archive path is a file");
        }

        CRUDResult<Plant> result = repository.deletePlant(plant, "Patricia");

        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.FOLDER_IS_FILE, result.userMessages().getFirst().getErrorCode());
        assertEquals(1, repository.findAllPlants().size());
        assertEquals("Moni", repository.findPlantById(plant.getId()).orElseThrow().getPersonalName());
        JsonPlantRepository restarted = repository(dataFolder, archivePath);
        assertTrue(restarted.load().isEmpty());
        assertEquals("Moni", restarted.findPlantById(plant.getId()).orElseThrow().getPersonalName());
    }

    private JsonPlantRepository repository(File dataFolder, File archiveFolder) {
        return new JsonPlantRepository(dataFolder, archiveFolder, new ObjectMapper(), TEST_CLOCK);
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
