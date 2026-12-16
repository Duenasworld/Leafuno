package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Plant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JsonPlantRepositoryTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);
    private static final Clock TEST_CLOCK = Clock.fixed(
            TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    @TempDir File tempDirectory;

    @Test
    void savesAndReloadsPlants() {
        File data = new File(tempDirectory, "data");
        File archive = new File(tempDirectory, "archive");
        Plant expected = plant("plant-1", "Moni");
        JsonPlantRepository repository = repository(data, archive);

        assertSame(expected, repository.addPlant(expected));
        JsonPlantRepository reloaded = repository(data, archive);
        assertTrue(reloaded.load().warnings().isEmpty());

        Plant actual = reloaded.findPlantById("plant-1").orElseThrow();
        assertEquals(expected.getPersonalName(), actual.getPersonalName());
        assertEquals(expected.getPlantSpeciesId(), actual.getPlantSpeciesId());
        assertEquals(expected.getLocationId(), actual.getLocationId());
        assertEquals(expected.getLastWateredDate(), actual.getLastWateredDate());
        assertEquals(expected.getPlantNotes(), actual.getPlantNotes());
        assertEquals(expected.getCreationDateTime(), actual.getCreationDateTime());
        assertEquals(expected.getUpdateDateTime(), actual.getUpdateDateTime());
        assertEquals(expected.getCreatedBy(), actual.getCreatedBy());
        assertEquals(expected.getUpdatedBy(), actual.getUpdatedBy());
        assertTrue(reloaded.findPlantById("unknown").isEmpty());
    }

    @Test
    void allowsTheSamePersonalNameForDifferentLocations() {
        JsonPlantRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        repository.addPlant(plant("plant-1", "Moni"));
        Plant atAnotherLocation = plant("plant-2", " moni ");
        atAnotherLocation.setLocationId("location-2");

        repository.addPlant(atAnotherLocation);

        assertEquals(2, repository.findAllPlants().size());
    }
    @Test
    void rejectsDuplicatePlantKeyIgnoringNameCaseAndWhitespace() {
        JsonPlantRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        repository.addPlant(plant("plant-1", "Mo   ni"));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> repository.addPlant(plant("plant-2", "  mo ni  ")));

        assertEquals(UserCode.PLANT_NAME_ALREADY_USED, exception.getErrorCodes().getFirst());
        assertEquals(1, repository.findAllPlants().size());
    }

    @Test
    void treatsNullPersonalNameAsEmptyOnlyForDuplicateComparison() {
        JsonPlantRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        Plant first = plant("plant-1", null);
        repository.addPlant(first);

        ConflictException exception = assertThrows(ConflictException.class,
                () -> repository.addPlant(plant("plant-2", "")));

        assertEquals(UserCode.PLANT_NAME_ALREADY_USED, exception.getErrorCodes().getFirst());
        assertNull(first.getPersonalName());
    }

    @Test
    void rejectsUpdateThatWouldDuplicateAnotherPlant() {
        JsonPlantRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        Plant first = plant("plant-1", "Moni");
        Plant second = plant("plant-2", "Pilea");
        repository.addPlant(first);
        repository.addPlant(second);

        ConflictException exception = assertThrows(ConflictException.class,
                () -> repository.updatePlant(second, new PlantUpdateDeleteInput(
                        second.getId(), " moni ", second.getPlantSpeciesId(), second.getLocationId(),
                        TODAY, "Notes", "Patricia")));

        assertEquals(UserCode.PLANT_NAME_ALREADY_USED, exception.getErrorCodes().getFirst());
        assertEquals("Pilea", repository.findPlantById(second.getId()).orElseThrow().getPersonalName());
    }

    @Test
    void rejectsUpdateAndDeleteForMissingPlantIds() {
        JsonPlantRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));

        NotFoundException updateError = assertThrows(NotFoundException.class,
                () -> repository.updatePlant(plant("missing", "Moni"), new PlantUpdateDeleteInput(
                        "missing", "Moni", "monstera_deliciosa", "location-1", TODAY,
                        "Notes", "Patricia")));
        NotFoundException deleteError = assertThrows(NotFoundException.class,
                () -> repository.deletePlant("missing"));

        assertEquals(UserCode.PLANT_NOT_FOUND, updateError.getErrorCodes().getFirst());
        assertEquals(UserCode.PLANT_NOT_FOUND, deleteError.getErrorCodes().getFirst());
    }

    @Test
    void updatesPlantAndPreservesCreationMetadataAndEditableNotes() {
        JsonPlantRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        Plant original = plant("plant-update", "Old name");
        repository.addPlant(original);
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                original.getId(), "New name", "pothos", "location-2",
                LocalDate.of(2026, 12, 3), "Updated note", "Patricia");

        Plant updated = repository.updatePlant(original, input);

        assertNotSame(original, updated);
        assertEquals("New name", updated.getPersonalName());
        assertEquals("Updated note", updated.getPlantNotes());
        assertEquals(original.getCreationDateTime(), updated.getCreationDateTime());
        assertEquals(original.getCreatedBy(), updated.getCreatedBy());
        assertEquals("Patricia", updated.getUpdatedBy());
        assertEquals(updated, repository.findPlantById(original.getId()).orElseThrow());
    }

    @Test
    void rejectsWateringUpdateWhenDuplicateKeysAlreadyExistInStoredData() throws Exception {
        File dataFolder = new File(tempDirectory, "data");
        assertTrue(dataFolder.mkdir());
        String storedPlants = "["
                + "{\"id\":\"plant-1\",\"personalName\":\"Moni\",\"plantSpeciesId\":\"species-1\",\"locationId\":\"location-1\"},"
                + "{\"id\":\"plant-2\",\"personalName\":\"Moni\",\"plantSpeciesId\":\"species-1\",\"locationId\":\"location-1\"}"
                + "]";
        Files.writeString(new File(dataFolder, "plant.json").toPath(), storedPlants);
        JsonPlantRepository repository = repository(dataFolder, new File(tempDirectory, "archive"));
        repository.load();
        Plant existing = repository.findPlantById("plant-1").orElseThrow();

        ConflictException exception = assertThrows(ConflictException.class,
                () -> repository.updatePlantWateringDate(existing,
                        new PlantWateringConfirmationInput("plant-1", "Patricia", Optional.of(TODAY))));

        assertEquals(UserCode.PLANT_NAME_ALREADY_USED, exception.getErrorCodes().getFirst());
        assertEquals(2, repository.findAllPlants().size());
    }
    @Test
    void wateringConfirmationUsesSelectedDateOrClockToday() {
        JsonPlantRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        Plant original = plant("plant-watered", "Moni");
        repository.addPlant(original);

        Plant backdated = repository.updatePlantWateringDate(original,
                new PlantWateringConfirmationInput(original.getId(), "Patricia",
                        Optional.of(TODAY.minusDays(1))));
        assertEquals(TODAY.minusDays(1), backdated.getLastWateredDate());

        Plant today = repository.updatePlantWateringDate(backdated,
                new PlantWateringConfirmationInput(original.getId(), "Patricia", Optional.empty()));
        assertEquals(TODAY, today.getLastWateredDate());
    }

    @Test
    void storageFailureDoesNotChangeInMemoryPlant() throws Exception {
        File data = new File(tempDirectory, "data");
        File archive = new File(tempDirectory, "archive");
        JsonPlantRepository repository = repository(data, archive);
        Plant original = plant("plant-1", "Moni");
        repository.addPlant(original);
        assertTrue(archive.delete());
        try (FileWriter writer = new FileWriter(archive, StandardCharsets.UTF_8)) {
            writer.write("not a directory");
        }

        StorageException exception = assertThrows(StorageException.class,
                () -> repository.updatePlant(original, new PlantUpdateDeleteInput(
                        original.getId(), "Changed", "pothos", "location-2",
                        TODAY, "Changed note", "Patricia")));

        assertEquals(UserCode.FOLDER_IS_FILE, exception.getErrorCodes().getFirst());
        assertEquals("Moni", repository.findPlantById(original.getId()).orElseThrow().getPersonalName());
    }

    @Test
    void rejectsWateringConfirmationForMissingPlant() {
        JsonPlantRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> repository.updatePlantWateringDate(plant("missing", "Moni"),
                        new PlantWateringConfirmationInput("missing", "Patricia", Optional.empty())));

        assertEquals(UserCode.PLANT_NOT_FOUND, exception.getErrorCodes().getFirst());
    }
    @Test
    void deletesPlantById() {
        JsonPlantRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        Plant plant = plant("plant-delete", "Moni");
        repository.addPlant(plant);

        repository.deletePlant(plant.getId());

        assertTrue(repository.findAllPlants().isEmpty());
    }

    private JsonPlantRepository repository(File dataFolder, File archiveFolder) {
        return new JsonPlantRepository(dataFolder, archiveFolder, new ObjectMapper(), TEST_CLOCK);
    }

    private Plant plant(String id, String name) {
        Plant plant = new Plant();
        plant.setId(id);
        plant.setPersonalName(name);
        plant.setPlantSpeciesId("monstera_deliciosa");
        plant.setLocationId("location-1");
        plant.setLastWateredDate(LocalDate.of(2026, 11, 25));
        plant.setPlantNotes("Notes");
        plant.setCreationDateTime(LocalDateTime.of(2026, 11, 20, 10, 15));
        plant.setUpdateDateTime(LocalDateTime.of(2026, 11, 21, 11, 30));
        plant.setCreatedBy("Patricia");
        plant.setUpdatedBy("Patricia");
        return plant;
    }
}




