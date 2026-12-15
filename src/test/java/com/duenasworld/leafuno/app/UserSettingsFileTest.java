package com.duenasworld.leafuno.app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserSettingsFileTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void savesSettingsInsideTheSuppliedUserDirectory() throws Exception {
        UserSettingsFile settings = new UserSettingsFile(temporaryDirectory.toFile());
        File dataFolder = temporaryDirectory.resolve("plant-data").toFile();

        assertFalse(settings.exists());
        assertEquals(temporaryDirectory.resolve("Leafuno").toFile(), settings.getDefaultDataFolder());

        settings.save("Patricia", dataFolder);

        assertTrue(settings.exists());
        Properties saved = new Properties();
        try (InputStream input = Files.newInputStream(
                temporaryDirectory.resolve("Leafuno/application-user.properties"))) {
            saved.load(input);
        }
        assertEquals("Patricia", saved.getProperty("app.user.name"));
        assertEquals(dataFolder.getAbsolutePath(), saved.getProperty("app.user.data-storage-location"));
        assertEquals(new File(dataFolder, "Archive").getAbsolutePath(),
                saved.getProperty("app.user.data-storage-location-archive"));
    }

    @Test
    void savesWhenTheSettingsFolderAlreadyExists() throws Exception {
        Path appFolder = temporaryDirectory.resolve("Leafuno");
        Files.createDirectory(appFolder);
        UserSettingsFile settings = new UserSettingsFile(temporaryDirectory.toFile());

        settings.save("Patricia", temporaryDirectory.toFile());

        assertTrue(settings.exists());
    }
    @Test
    void reportsAnIoErrorWhenTheSettingsFolderCannotBeCreated() throws Exception {
        Path userHomeFile = temporaryDirectory.resolve("user-home-file");
        Files.writeString(userHomeFile, "blocks the Leafuno directory");
        UserSettingsFile settings = new UserSettingsFile(userHomeFile.toFile());

        assertThrows(IOException.class,
                () -> settings.save("Patricia", temporaryDirectory.toFile()));
        assertFalse(settings.exists());
    }
}

