package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Plant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    void existingEmptyFileThrowsStorageException() throws Exception {
        writeJson("");

        StorageException exception = assertThrows(StorageException.class, () -> loader().load());
        assertEquals(UserCode.FILE_LOAD_ERROR_SOURCE_DAMAGED, exception.getErrorCodes().getFirst());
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
    void rejectsInvalidRootStructure() throws Exception {
        writeJson("{\"plants\":[]}");

        StorageException exception = assertThrows(StorageException.class, () -> loader().load());
        assertEquals(UserCode.FILE_STRUCTURE_INVALID, exception.getErrorCodes().getFirst());
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        writeJson("[");

        StorageException exception = assertThrows(StorageException.class, () -> loader().load());
        assertEquals(UserCode.FILE_LOAD_ERROR, exception.getErrorCodes().getFirst());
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
