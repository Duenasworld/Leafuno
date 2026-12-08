package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks safe JSON writes, backup rotation, and failure reporting.
 *
 * @author Patricia Lüthi
 */
class JsonFileStoreTest {

    @TempDir
    File tempDirectory;

    @Test
    void savesEntriesAndRotatesOldBackupToArchive() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonFileStore<Plant> store = createStore(dataFolder, archiveFolder);

        assertTrue(store.save(List.of(plant("plant-1", "Moni"))).isEmpty());
        assertTrue(new File(dataFolder, "plant.json").isFile());

        assertTrue(store.save(List.of(plant("plant-2", "Basil"))).isEmpty());
        assertTrue(new File(dataFolder, "plant.bak").isFile());

        assertTrue(store.save(List.of(plant("plant-3", "Pilea"))).isEmpty());

        File[] archivedBackups = archiveFolder.listFiles((directory, name) ->
                name.matches("plant-\\d{8}_\\d{9}\\.json"));
        assertTrue(archivedBackups != null && archivedBackups.length == 1);

        JsonFileLoad<Plant> loader = new JsonFileLoad<>(
                new JsonFileTarget("plant", dataFolder, new ObjectMapper()),
                Plant.class,
                OccuredAt.LOAD_PLANTS
        );
        assertEquals("plant-3", loader.load().items().getFirst().getId());
    }

    @Test
    void savesAnEmptyListAsAnEmptyJsonArray() {
        File dataFolder = new File(tempDirectory, "data");
        JsonFileStore<Plant> store = createStore(dataFolder, new File(tempDirectory, "archive"));

        List<UserMessage> messages = store.save(List.of());

        assertTrue(messages.isEmpty());
        assertEquals("[]", readFile(new File(dataFolder, "plant.json")));
        assertTrue(new JsonFileLoad<>(
                new JsonFileTarget("plant", dataFolder, new ObjectMapper()),
                Plant.class,
                OccuredAt.LOAD_PLANTS
        ).load().items().isEmpty());
    }

    @Test
    void reportsInvalidDataFolderWithoutThrowing() throws Exception {
        File dataPath = new File(tempDirectory, "not-a-folder");
        try (FileWriter writer = new FileWriter(dataPath, StandardCharsets.UTF_8)) {
            writer.write("occupied");
        }

        JsonFileStore<Plant> store = createStore(dataPath, new File(tempDirectory, "archive"));

        List<UserMessage> messages = store.save(List.of(plant("plant-1", "Moni")));

        assertEquals(1, messages.size());
        assertEquals(UserMessage.Type.ERROR, messages.getFirst().getType());
        assertEquals(UserCode.FOLDER_IS_FILE, messages.getFirst().getErrorCode());
    }

    @Test
    void leavesPreviousJsonUntouchedWhenWritingTemporaryFileFails() {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonFileStore<Object> store = new JsonFileStore<>(
                new JsonFileTarget("plant", dataFolder, archiveFolder, new ObjectMapper()),
                OccuredAt.SAVE_STORE_NEW_PLANT_ENTRY
        );

        assertTrue(store.save(List.of("keep-this-value")).isEmpty());

        File temporaryPath = new File(dataFolder, "plant.tmp");
        assertTrue(temporaryPath.mkdir());

        List<UserMessage> messages = store.save(List.of(plant("plant-2", "Pilea")));

        assertEquals(1, messages.size());
        assertEquals(UserCode.FILE_SAVE_ERROR, messages.getFirst().getErrorCode());

        JsonFileLoad<String> loader = new JsonFileLoad<>(
                new JsonFileTarget("plant", dataFolder, new ObjectMapper()),
                String.class,
                OccuredAt.LOAD_PLANTS
        );
        assertEquals(List.of("keep-this-value"), loader.load().items());
        assertTrue(temporaryPath.isDirectory());
    }

    private JsonFileStore<Plant> createStore(File dataFolder, File archiveFolder) {
        return new JsonFileStore<>(
                new JsonFileTarget("plant", dataFolder, archiveFolder, new ObjectMapper()),
                OccuredAt.SAVE_STORE_NEW_PLANT_ENTRY
        );
    }

    private Plant plant(String id, String name) {
        Plant plant = new Plant();
        plant.setId(id);
        plant.setPersonalName(name);
        return plant;
    }

    private String readFile(File file) {
        try {
            return java.nio.file.Files.readString(file.toPath(), StandardCharsets.UTF_8);
        } catch (java.io.IOException exception) {
            throw new AssertionError("Could not read test file", exception);
        }
    }

    @Test
    void storeWithoutArchiveFolderIsRejected() {
        JsonFileTarget readOnlyTarget = new JsonFileTarget("plant", tempDirectory, new ObjectMapper());

        assertThrows(IllegalArgumentException.class,
                () -> new JsonFileStore<Plant>(readOnlyTarget, OccuredAt.SAVE_STORE_NEW_PLANT_ENTRY));
    }

}
