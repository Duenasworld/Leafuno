package com.duenasworld.leafuno.infrastructure.persistence;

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
