package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Plant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks loading of stored entries and non-fatal load problems.
 *
 * @author Patricia Lüthi
 */
class JsonFileLoadTest {

    @TempDir
    File tempDirectory;

    @Test
    void missingFileReturnsEmptyItemsAndNoWarnings() {
        LoadResult<Plant> result = loader().load();

        assertTrue(result.items().isEmpty());
        assertTrue(result.warnings().isEmpty());
    }

    @Test
    void archivesAnExistingEmptyFileAndReturnsWarning() throws Exception {
        writeJson("");

        LoadResult<Plant> result = loader().load();

        assertTrue(result.items().isEmpty());
        assertEquals(UserCode.FILE_LOAD_ERROR_SOURCE_DAMAGED, result.warnings().getFirst().code());
        assertEquals("plant_defect.json", result.warnings().getFirst().context());
        assertTrue(new File(tempDirectory, "plant_defect.json").isFile());
        assertFalse(new File(tempDirectory, "plant.json").exists());
    }

    @Test
    void emptyArrayIsAValidEmptyFile() throws Exception {
        writeJson("[]");

        LoadResult<Plant> result = loader().load();

        assertTrue(result.items().isEmpty());
        assertTrue(result.warnings().isEmpty());
    }

    @Test
    void loadsValidEntriesAndSkipsOnlyInvalidEntry() throws Exception {
        writeJson("["
                + "{\"id\":\"valid-plant\",\"personalName\":\"Moni\",\"lastWateredDate\":\"2026-12-07\"},"
                + "{\"id\":\"invalid-plant\",\"lastWateredDate\":\"not-a-date\"}"
                + "]");

        LoadResult<Plant> result = loader().load();

        assertEquals(1, result.items().size());
        assertEquals("valid-plant", result.items().getFirst().getId());
        assertEquals(1, result.warnings().size());
        assertEquals(UserCode.FILE_ENTRY_INVALID, result.warnings().getFirst().code());
    }

    @Test
    void archivesInvalidRootStructureAndReturnsWarning() throws Exception {
        writeJson("{\"plants\":[]}");

        LoadResult<Plant> result = loader().load();

        assertTrue(result.items().isEmpty());
        assertEquals(UserCode.FILE_STRUCTURE_INVALID, result.warnings().getFirst().code());
        assertTrue(new File(tempDirectory, "plant_defect.json").isFile());
    }

    @Test
    void archivesMalformedJsonAndReturnsWarning() throws Exception {
        writeJson("[");

        LoadResult<Plant> result = loader().load();

        assertTrue(result.items().isEmpty());
        assertEquals(UserCode.FILE_LOAD_ERROR_SOURCE_DAMAGED, result.warnings().getFirst().code());
        assertTrue(new File(tempDirectory, "plant_defect.json").isFile());
    }

    @Test
    void preservesPreviousDefectCopyWhenAnotherDamagedFileIsLoaded() throws Exception {
        writeJson("[");
        loader().load();
        File firstDefect = new File(tempDirectory, "plant_defect.json");
        String firstCopy = Files.readString(firstDefect.toPath());

        writeJson("{\"plants\":[]}");
        LoadResult<Plant> result = loader().load();

        assertEquals(UserCode.FILE_STRUCTURE_INVALID, result.warnings().getFirst().code());
        assertEquals(firstCopy, Files.readString(firstDefect.toPath()));
        assertTrue(new File(tempDirectory, result.warnings().getFirst().context()).isFile());
    }

    @Test
    void restoresBackupWhenPrimaryFileIsMissing() throws Exception {
        Files.writeString(new File(tempDirectory, "plant.bak").toPath(),
                "[{\"id\":\"recovered-plant\",\"personalName\":\"Moni\"}]");

        LoadResult<Plant> result = loader().load();

        assertEquals("recovered-plant", result.items().getFirst().getId());
        assertTrue(new File(tempDirectory, "plant.json").isFile());
        assertFalse(new File(tempDirectory, "plant.bak").exists());
        assertTrue(result.warnings().isEmpty());
    }

    private JsonFileLoad<Plant> loader() {
        return new JsonFileLoad<>(
                new JsonFileTarget("plant", tempDirectory, new ObjectMapper()),
                Plant.class
        );
    }

    private void writeJson(String json) throws Exception {
        File file = new File(tempDirectory, "plant.json");
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(file, StandardCharsets.UTF_8, false))) {
            writer.write(json);
        }
    }


}
