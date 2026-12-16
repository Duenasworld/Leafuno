package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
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

import static org.junit.jupiter.api.Assertions.*;

class JsonLocationRepositoryTest {
    @TempDir File tempDirectory;

    @Test
    void savesAndReloadsLocationFields() {
        File data = new File(tempDirectory, "data");
        File archive = new File(tempDirectory, "archive");
        JsonLocationRepository repository = repository(data, archive);
        Location expected = location("location-1", "Living room", "Window");

        assertSame(expected, repository.addLocation(expected));
        JsonLocationRepository reloaded = repository(data, archive);
        assertTrue(reloaded.load().warnings().isEmpty());
        Location actual = reloaded.findLocationById(expected.getId()).orElseThrow();

        assertEquals(expected.getLocationName(), actual.getLocationName());
        assertEquals(expected.getSpotName(), actual.getSpotName());
        assertEquals(expected.getLightLevel(), actual.getLightLevel());
        assertEquals(expected.getTemperatureLevel(), actual.getTemperatureLevel());
        assertEquals(expected.getLocationNotes(), actual.getLocationNotes());
        assertEquals(expected.getCreationDateTime(), actual.getCreationDateTime());
        assertEquals(expected.getUpdateDateTime(), actual.getUpdateDateTime());
        assertEquals(expected.getCreatedBy(), actual.getCreatedBy());
        assertEquals(expected.getUpdatedBy(), actual.getUpdatedBy());
    }

    @Test
    void rejectsDuplicateNamesIgnoringCaseAndWhitespace() {
        JsonLocationRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        repository.addLocation(location("location-1", "Living   room", "Window   frame"));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> repository.addLocation(location("location-2", " living ROOM ", " window frame ")));

        assertEquals(UserCode.LOCATION_NAME_ALREADY_USED, exception.getErrorCodes().getFirst());
        assertEquals(1, repository.findAllLocations().size());
    }

    @Test
    void treatsNullNamesAsEmptyOnlyForDuplicateComparison() {
        JsonLocationRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        Location first = location("location-1", null, null);
        repository.addLocation(first);

        ConflictException exception = assertThrows(ConflictException.class,
                () -> repository.addLocation(location("location-2", "", "")));

        assertEquals(UserCode.LOCATION_NAME_ALREADY_USED, exception.getErrorCodes().getFirst());
        assertNull(first.getLocationName());
        assertNull(first.getSpotName());
    }

    @Test
    void rejectsUpdateThatWouldDuplicateAnotherLocation() {
        JsonLocationRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        Location first = location("location-1", "Living room", "Window");
        Location second = location("location-2", "Office", "Desk");
        repository.addLocation(first);
        repository.addLocation(second);

        ConflictException exception = assertThrows(ConflictException.class,
                () -> repository.updateLocation(second, new LocationUpdateDeleteInput(
                        second.getId(), " living ROOM ", " window ", second.getLightLevel(),
                        second.getTemperatureLevel(), "Notes", "Patricia")));

        assertEquals(UserCode.LOCATION_NAME_ALREADY_USED, exception.getErrorCodes().getFirst());
        assertEquals("Office", repository.findLocationById(second.getId()).orElseThrow().getLocationName());
    }

    @Test
    void rejectsUpdateAndDeleteForMissingLocationIds() {
        JsonLocationRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));

        NotFoundException updateError = assertThrows(NotFoundException.class,
                () -> repository.updateLocation(location("missing", "Room", "Spot"),
                        new LocationUpdateDeleteInput("missing", "Room", "Spot",
                                LightLevel.BRIGHT, TemperatureLevel.NORMAL, "Notes", "Patricia")));
        NotFoundException deleteError = assertThrows(NotFoundException.class,
                () -> repository.deleteLocation("missing"));

        assertEquals(UserCode.LOCATION_NOT_FOUND, updateError.getErrorCodes().getFirst());
        assertEquals(UserCode.LOCATION_NOT_FOUND, deleteError.getErrorCodes().getFirst());
    }

    @Test
    void updatesEditableNotesAndKeepsCreationMetadata() {
        JsonLocationRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        Location original = location("location-update", "Old room", "Old spot");
        repository.addLocation(original);
        LocationUpdateDeleteInput input = new LocationUpdateDeleteInput(
                original.getId(), "New room", "Desk", LightLevel.DIRECT_SUN,
                TemperatureLevel.COOL, "Updated notes", "Patricia");

        Location updated = repository.updateLocation(original, input);

        assertEquals("New room", updated.getLocationName());
        assertEquals("Desk", updated.getSpotName());
        assertEquals("Updated notes", updated.getLocationNotes());
        assertEquals(original.getCreationDateTime(), updated.getCreationDateTime());
        assertEquals(original.getCreatedBy(), updated.getCreatedBy());
        assertEquals("Patricia", updated.getUpdatedBy());
    }

    @Test
    void storageFailureKeepsOriginalLocationInMemory() throws Exception {
        File data = new File(tempDirectory, "data");
        File archive = new File(tempDirectory, "archive");
        JsonLocationRepository repository = repository(data, archive);
        Location original = location("location-1", "Living room", "Window");
        repository.addLocation(original);
        assertTrue(archive.delete());
        try (FileWriter writer = new FileWriter(archive, StandardCharsets.UTF_8)) {
            writer.write("not a directory");
        }

        StorageException exception = assertThrows(StorageException.class,
                () -> repository.updateLocation(original, new LocationUpdateDeleteInput(
                        original.getId(), "Changed", "Desk", LightLevel.SHADE,
                        TemperatureLevel.WARM, "Notes", "Patricia")));

        assertEquals(UserCode.FOLDER_IS_FILE, exception.getErrorCodes().getFirst());
        assertEquals("Living room", repository.findLocationById(original.getId())
                .orElseThrow().getLocationName());
    }

    @Test
    void deletesLocationById() {
        JsonLocationRepository repository = repository(new File(tempDirectory, "data"),
                new File(tempDirectory, "archive"));
        Location location = location("location-delete", "Living room", "Window");
        repository.addLocation(location);

        repository.deleteLocation(location.getId());

        assertTrue(repository.findAllLocations().isEmpty());
    }

    private JsonLocationRepository repository(File data, File archive) {
        return new JsonLocationRepository(data, archive, new ObjectMapper());
    }

    private Location location(String id, String name, String spot) {
        Location location = new Location();
        location.setId(id);
        location.setLocationName(name);
        location.setSpotName(spot);
        location.setLightLevel(LightLevel.BRIGHT);
        location.setTemperatureLevel(TemperatureLevel.WARM);
        location.setLocationNotes("Notes");
        location.setCreationDateTime(LocalDateTime.of(2026, 11, 20, 9, 0));
        location.setUpdateDateTime(LocalDateTime.of(2026, 11, 22, 14, 45));
        location.setCreatedBy("Patricia");
        location.setUpdatedBy("Patricia");
        return location;
    }
}

