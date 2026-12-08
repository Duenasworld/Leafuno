package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Plant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    void missingFileReturnsEmptyItemsAndNoMessages() {
        LoadResult<Plant> result = loader().load();

        assertTrue(result.items().isEmpty());
        assertTrue(result.messages().isEmpty());
    }

    @Test
    void existingEmptyFileReturnsLoadErrorInsteadOfFailing() throws Exception {
        writeJson("");

        LoadResult<Plant> result = loader().load();

        assertTrue(result.items().isEmpty());
        assertEquals(1, result.messages().size());
        assertEquals(UserCode.FILE_LOAD_ERROR, result.messages().getFirst().getErrorCode());
    }

    @Test
    void emptyArrayIsAValidEmptyFile() throws Exception {
        writeJson("[]");

        LoadResult<Plant> result = loader().load();

        assertTrue(result.items().isEmpty());
        assertTrue(result.messages().isEmpty());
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
        assertEquals(1, result.messages().size());
        assertEquals(UserCode.FILE_ENTRY_INVALID, result.messages().getFirst().getErrorCode());
    }

    @Test
    void reportsInvalidRootStructure() throws Exception {
        writeJson("{\"plants\":[]}");

        LoadResult<Plant> result = loader().load();

        assertTrue(result.items().isEmpty());
        assertEquals(1, result.messages().size());
        assertEquals(UserCode.FILE_STRUCTURE_INVALID, result.messages().getFirst().getErrorCode());
    }

    @Test
    void reportsMalformedJson() throws Exception {
        writeJson("[");

        LoadResult<Plant> result = loader().load();

        assertTrue(result.items().isEmpty());
        assertEquals(1, result.messages().size());
        assertEquals(UserCode.FILE_LOAD_ERROR, result.messages().getFirst().getErrorCode());
    }

    private JsonFileLoad<Plant> loader() {
        return new JsonFileLoad<>(
                new JsonFileTarget("plant", tempDirectory, new ObjectMapper()),
                Plant.class,
                OccuredAt.LOAD_PLANTS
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
