package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Plant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Checks JSON writes, backup rotation, and storage failures. */
class JsonFileStoreTest {

    @TempDir
    File tempDirectory;

    @Test
    void savesEntriesAndArchivesThePreviousBackup() throws Exception {
        File dataFolder = new File(tempDirectory, "data");
        File archiveFolder = new File(tempDirectory, "archive");
        JsonFileStore<Plant> store = createStore(dataFolder, archiveFolder);

        store.save(List.of(plant("plant-1", "Moni")));
        store.save(List.of(plant("plant-2", "Basil")));
        store.save(List.of(plant("plant-3", "Pilea")));

        assertTrue(new File(dataFolder, "plant.json").isFile());
        assertTrue(new File(dataFolder, "plant.bak").isFile());
        File[] archived = archiveFolder.listFiles((dir, name) ->
                name.matches("plant-\\d{8}_\\d{9}\\.json"));
        assertNotNull(archived);
        assertEquals(1, archived.length);
        assertTrue(java.nio.file.Files.readString(new File(dataFolder, "plant.bak").toPath())
                .contains("\"id\":\"plant-2\""));
        assertEquals("plant-3", new JsonFileLoad<>(
                new JsonFileTarget("plant", dataFolder, new ObjectMapper()), Plant.class)
                .load().items().getFirst().getId());
    }

    @Test
    void savesAnEmptyListAsAnEmptyJsonArray() throws Exception {
        File dataFolder = new File(tempDirectory, "data");
        createStore(dataFolder, new File(tempDirectory, "archive")).save(List.of());

        assertEquals("[]", java.nio.file.Files.readString(
                new File(dataFolder, "plant.json").toPath(), StandardCharsets.UTF_8));
    }

    @Test
    void throwsStorageExceptionWhenDataPathIsAFile() throws Exception {
        File dataPath = new File(tempDirectory, "not-a-folder");
        try (FileWriter writer = new FileWriter(dataPath, StandardCharsets.UTF_8)) {
            writer.write("occupied");
        }

        StorageException exception = assertThrows(StorageException.class,
                () -> createStore(dataPath, new File(tempDirectory, "archive"))
                        .save(List.of(plant("plant-1", "Moni"))));

        assertEquals(UserCode.FOLDER_IS_FILE, exception.getErrorCodes().getFirst());
    }

    @Test
    void keepsPreviousJsonWhenWritingTemporaryFileFails() {
        File dataFolder = new File(tempDirectory, "data");
        JsonFileStore<Object> store = new JsonFileStore<>(
                new JsonFileTarget("plant", dataFolder, new File(tempDirectory, "archive"),
                        new ObjectMapper()));
        store.save(List.of("keep-this-value"));
        File temporaryPath = new File(dataFolder, "plant.tmp");
        assertTrue(temporaryPath.mkdir());

        StorageException exception = assertThrows(StorageException.class,
                () -> store.save(List.of("replacement")));

        assertEquals(UserCode.FILE_SAVE_ERROR, exception.getErrorCodes().getFirst());
        assertEquals(List.of("keep-this-value"), new JsonFileLoad<>(
                new JsonFileTarget("plant", dataFolder, new ObjectMapper()), String.class)
                .load().items());
        assertTrue(temporaryPath.isDirectory());
    }

    @Test
    void rejectsReadOnlyTargetWithoutArchiveFolder() {
        JsonFileTarget target = new JsonFileTarget("plant", tempDirectory, new ObjectMapper());
        assertThrows(IllegalArgumentException.class, () -> new JsonFileStore<Plant>(target));
    }

    @Test
    void reportsDirectoryCreationFailureWhenParentPathIsAFile() throws Exception {
        File blockingFile = new File(tempDirectory, "blocking-file");
        try (FileWriter writer = new FileWriter(blockingFile, StandardCharsets.UTF_8)) {
            writer.write("not a directory");
        }
        File dataFolder = new File(new File(blockingFile, "missing-parent"), "data");

        StorageException exception = assertThrows(StorageException.class,
                () -> createStore(dataFolder, new File(tempDirectory, "archive"))
                        .save(List.of(plant("plant-1", "Moni"))));

        assertEquals(UserCode.FOLDER_ERROR_INVALID_SIGNS, exception.getErrorCodes().getFirst());
        assertFalse(dataFolder.exists());
    }

    @Test
    void preservesPrimaryWhenBackupPreparationFails() throws Exception {
        File dataFolder = new File(tempDirectory, "data");
        JsonFileStore<Plant> store = createStore(dataFolder, new File(tempDirectory, "archive"));
        store.save(List.of(plant("plant-1", "Moni")));
        assertTrue(new File(dataFolder, "plant.bak.tmp").mkdir());
        java.nio.file.Files.writeString(new File(dataFolder, "plant.bak.tmp/occupied").toPath(), "block replacement");

        StorageException exception = assertThrows(StorageException.class,
                () -> store.save(List.of(plant("plant-2", "Basil"))));

        assertEquals(UserCode.FILE_SAVE_ERROR, exception.getErrorCodes().getFirst());
        assertEquals("plant-1", new JsonFileLoad<>(
                new JsonFileTarget("plant", dataFolder, new ObjectMapper()), Plant.class)
                .load().items().getFirst().getId());
    }
    @Test
    void keepsPreviousJsonWhenTemporaryJsonCannotBeReadBack() {
        File dataFolder = new File(tempDirectory, "data");
        JsonFileStore<Object> store = new JsonFileStore<>(new JsonFileTarget(
                "plant", dataFolder, new File(tempDirectory, "archive"), new ObjectMapper()));
        store.save(List.of("keep-this-value"));

        StorageException exception = assertThrows(StorageException.class,
                () -> store.save(List.of(new WriteOnlyValue("invalid candidate"))));

        assertEquals(UserCode.FILE_SAVE_ERROR, exception.getErrorCodes().getFirst());
        assertEquals(List.of("keep-this-value"), new JsonFileLoad<>(
                new JsonFileTarget("plant", dataFolder, new ObjectMapper()), Object.class)
                .load().items());
    }

    private static final class WriteOnlyValue {
        private final String value;

        private WriteOnlyValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
    private JsonFileStore<Plant> createStore(File dataFolder, File archiveFolder) {
        return new JsonFileStore<>(new JsonFileTarget(
                "plant", dataFolder, archiveFolder, new ObjectMapper()));
    }

    private Plant plant(String id, String name) {
        Plant plant = new Plant();
        plant.setId(id);
        plant.setPersonalName(name);
        return plant;
    }
}




