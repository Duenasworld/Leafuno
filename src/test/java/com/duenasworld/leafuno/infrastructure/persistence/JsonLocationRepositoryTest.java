package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks JSON persistence and lookup behavior for locations. */
class JsonLocationRepositoryTest {

    @TempDir
    File tempDirectory;

    @Test
    void savesAndReloadsEveryLocationFieldIncludingEnums() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonLocationRepository repository = repository(dataFolder, archiveFolder);
        Location expected = completeLocation("location-1");

        assertTrue(repository.addLocation(expected).isEmpty());
        JsonLocationRepository restarted = repository(dataFolder, archiveFolder);
        assertTrue(restarted.load().isEmpty());

        Location actual = restarted.findLocationById("location-1").orElseThrow();
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getRoomName(), actual.getRoomName());
        assertEquals(expected.getSpotName(), actual.getSpotName());
        assertEquals(expected.getLightLevel(), actual.getLightLevel());
        assertEquals(expected.getTemperatureLevel(), actual.getTemperatureLevel());
        assertEquals(expected.getLocationNotes(), actual.getLocationNotes());
        assertEquals(expected.getCreationDateTime(), actual.getCreationDateTime());
        assertEquals(expected.getChangeDateTime(), actual.getChangeDateTime());
        assertEquals(expected.getCreatedBy(), actual.getCreatedBy());
        assertEquals(expected.getUpdatedBy(), actual.getUpdatedBy());
        assertEquals(1, restarted.findAllLocations().size());
        assertTrue(restarted.findLocationById("unknown").isEmpty());
    }

    @Test
    void reportsSaveFailureWithoutAddingLocationToMemory() throws Exception {
        File dataPathThatIsAFile = new File(tempDirectory, "occupied-path");
        try (FileWriter writer = new FileWriter(dataPathThatIsAFile, StandardCharsets.UTF_8)) {
            writer.write("occupied");
        }
        JsonLocationRepository repository = repository(dataPathThatIsAFile, new File(tempDirectory, "archive"));

        var messages = repository.addLocation(completeLocation("location-2"));

        assertEquals(1, messages.size());
        assertEquals(UserCode.FOLDER_IS_FILE, messages.getFirst().getErrorCode());
        assertTrue(repository.findAllLocations().isEmpty());
    }

    @Test
    void rejectsDuplicateLocationKeyIgnoringCaseAndOuterWhitespace() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonLocationRepository repository = repository(dataFolder, archiveFolder);
        Location first = completeLocation("duplicate-1");
        Location duplicate = completeLocation("duplicate-2");
        duplicate.setRoomName("  wohnzimmer  ");
        duplicate.setSpotName("  fensterfront  ");

        assertTrue(repository.addLocation(first).isEmpty());
        var messages = repository.addLocation(duplicate);

        assertEquals(1, messages.size());
        assertEquals(UserCode.LOCATION_NAME_ALREADY_USED, messages.getFirst().getErrorCode());
        assertEquals(1, repository.findAllLocations().size());
    }

    @Test
    void updatesLocationAndPersistsUpdatedFieldsAndOriginalMetadata() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonLocationRepository repository = repository(dataFolder, archiveFolder);
        Location original = completeLocation("location-update");
        original.setRoomName("Old room");
        assertTrue(repository.addLocation(original).isEmpty());
        LocationUpdateDeleteInput input = new LocationUpdateDeleteInput(
                "location-update", "New room", "New spot", LightLevel.DIRECT_SUN,
                TemperatureLevel.COOL, "Patricia");

        CRUDResult<Location> result = repository.updateLocation(original, input);

        assertTrue(result.userMessages().isEmpty());
        assertNotSame(original, result.entity());
        assertEquals("Old room", original.getRoomName());
        assertEquals("New room", result.entity().getRoomName());
        assertEquals("New spot", result.entity().getSpotName());
        assertEquals(LightLevel.DIRECT_SUN, result.entity().getLightLevel());
        assertEquals(TemperatureLevel.COOL, result.entity().getTemperatureLevel());
        assertEquals(original.getCreationDateTime(), result.entity().getCreationDateTime());
        assertEquals(original.getCreatedBy(), result.entity().getCreatedBy());
        assertEquals(input.updatedBy(), result.entity().getUpdatedBy());
        assertTrue(result.entity().getChangeDateTime().isAfter(original.getChangeDateTime()));

        JsonLocationRepository restarted = repository(dataFolder, archiveFolder);
        assertTrue(restarted.load().isEmpty());
        Location reloaded = restarted.findLocationById("location-update").orElseThrow();
        assertEquals("New room", reloaded.getRoomName());
        assertEquals("New spot", reloaded.getSpotName());
        assertEquals(LightLevel.DIRECT_SUN, reloaded.getLightLevel());
        assertEquals(TemperatureLevel.COOL, reloaded.getTemperatureLevel());
        assertEquals(original.getCreationDateTime(), reloaded.getCreationDateTime());
        assertEquals(original.getCreatedBy(), reloaded.getCreatedBy());
        assertEquals(input.updatedBy(), reloaded.getUpdatedBy());
    }

    @Test
    void keepsLocationInMemoryAndOnDiskWhenUpdateSaveFails() throws Exception {
        File dataFolder = new File(tempDirectory, "data");
        File archivePath = new File(tempDirectory, "archive");
        JsonLocationRepository repository = repository(dataFolder, archivePath);
        Location original = completeLocation("location-update-failure");
        original.setRoomName("Original room");
        assertTrue(repository.addLocation(original).isEmpty());

        assertTrue(archivePath.delete());
        try (FileWriter writer = new FileWriter(archivePath, StandardCharsets.UTF_8)) {
            writer.write("archive path is a file");
        }
        LocationUpdateDeleteInput input = new LocationUpdateDeleteInput(
                "location-update-failure", "Changed room", "Changed spot", LightLevel.SHADE,
                TemperatureLevel.WARM, "Patricia");

        CRUDResult<Location> result = repository.updateLocation(original, input);

        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.FOLDER_IS_FILE, result.userMessages().getFirst().getErrorCode());
        assertSame(original, result.entity());
        assertEquals("Original room", repository.findLocationById("location-update-failure")
                .orElseThrow().getRoomName());

        JsonLocationRepository restarted = repository(dataFolder, archivePath);
        assertTrue(restarted.load().isEmpty());
        assertEquals("Original room", restarted.findLocationById("location-update-failure")
                .orElseThrow().getRoomName());
    }

    @Test
    void rejectsUpdateThatWouldDuplicateAnotherLocation() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonLocationRepository repository = repository(dataFolder, archiveFolder);
        Location first = completeLocation("duplicate-update-1");
        Location second = completeLocation("duplicate-update-2");
        second.setRoomName("Office");
        second.setSpotName("Desk");
        assertTrue(repository.addLocation(first).isEmpty());
        assertTrue(repository.addLocation(second).isEmpty());
        LocationUpdateDeleteInput input = new LocationUpdateDeleteInput(
                second.getId(), " wohnzimmer ", " fensterfront ", second.getLightLevel(),
                second.getTemperatureLevel(), "Patricia");

        CRUDResult<Location> result = repository.updateLocation(second, input);

        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.LOCATION_NAME_ALREADY_USED, result.userMessages().getFirst().getErrorCode());
        assertEquals("Wohnzimmer", repository.findLocationById(first.getId()).orElseThrow().getRoomName());
        assertEquals("Office", repository.findLocationById(second.getId()).orElseThrow().getRoomName());
    }

    @Test
    void deletesLocationAndPersistsDeletion() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonLocationRepository repository = repository(dataFolder, archiveFolder);
        Location location = completeLocation("location-delete");
        assertTrue(repository.addLocation(location).isEmpty());

        CRUDResult<Location> result = repository.deleteLocation(location, "Patricia");

        assertTrue(result.userMessages().isEmpty());
        assertNull(result.entity());
        assertTrue(repository.findAllLocations().isEmpty());
        JsonLocationRepository restarted = repository(dataFolder, archiveFolder);
        assertTrue(restarted.load().isEmpty());
        assertTrue(restarted.findAllLocations().isEmpty());
    }

    @Test
    void keepsLocationInMemoryAndOnDiskWhenDeleteSaveFails() throws Exception {
        File dataFolder = new File(tempDirectory, "data");
        File archivePath = new File(tempDirectory, "archive");
        JsonLocationRepository repository = repository(dataFolder, archivePath);
        Location location = completeLocation("location-delete-failure");
        assertTrue(repository.addLocation(location).isEmpty());

        assertTrue(archivePath.delete());
        try (FileWriter writer = new FileWriter(archivePath, StandardCharsets.UTF_8)) {
            writer.write("archive path is a file");
        }

        CRUDResult<Location> result = repository.deleteLocation(location, "Patricia");

        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.FOLDER_IS_FILE, result.userMessages().getFirst().getErrorCode());
        assertEquals(1, repository.findAllLocations().size());
        assertEquals("Wohnzimmer", repository.findLocationById(location.getId()).orElseThrow().getRoomName());
        JsonLocationRepository restarted = repository(dataFolder, archivePath);
        assertTrue(restarted.load().isEmpty());
        assertEquals("Wohnzimmer", restarted.findLocationById(location.getId()).orElseThrow().getRoomName());
    }

    private JsonLocationRepository repository(File dataFolder, File archiveFolder) {
        return new JsonLocationRepository(dataFolder, archiveFolder, new ObjectMapper());
    }

    private Location completeLocation(String id) {
        Location location = new Location();
        location.setId(id);
        location.setRoomName("Wohnzimmer");
        location.setSpotName("Fensterfront");
        location.setLightLevel(LightLevel.BRIGHT);
        location.setTemperatureLevel(TemperatureLevel.WARM);
        location.setLocationNotes("Keine direkte Mittagssonne.");
        location.setCreationDateTime(LocalDateTime.of(2026, 11, 20, 9, 0));
        location.setChangeDateTime(LocalDateTime.of(2026, 11, 22, 14, 45));
        location.setCreatedBy("Patricia");
        location.setUpdatedBy("Kollege");
        return location;
    }
}
