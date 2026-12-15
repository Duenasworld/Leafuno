package com.duenasworld.leafuno.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the file names derived by JsonFileTarget.
 *
 * @author Patricia Lüthi
 */
class JsonFileTargetTest {

    @TempDir
    File tempDirectory;

    @Test
    void derivesJsonBackupAndTemporaryFileNames() {
        JsonFileTarget target = new JsonFileTarget("plant", tempDirectory, new ObjectMapper());

        assertEquals(new File(tempDirectory, "plant.json"), target.json());
        assertEquals(new File(tempDirectory, "plant.bak"), target.bak());
        assertEquals(new File(tempDirectory, "plant.bak.tmp"), target.backupTmp());
        assertEquals(new File(tempDirectory, "plant.tmp"), target.tmp());
        assertEquals(new File(tempDirectory, "plant_defect.json"), target.defect());
        assertNull(target.archiveFolder());
    }
    @Test
    void choosesAnotherDefectPathWithoutReplacingThePreviousCopy() throws Exception {
        JsonFileTarget target = new JsonFileTarget("plant", tempDirectory, new ObjectMapper());
        File first = target.nextDefectFile();
        assertEquals(target.defect(), first);
        java.nio.file.Files.writeString(first.toPath(), "keep this recovery copy");

        File second = target.nextDefectFile();

        assertTrue(second.getName().matches("plant_defect_\\d{8}_\\d{9}(?:_\\d+)?.json"));
        assertNotEquals(first, second);
        assertEquals("keep this recovery copy", java.nio.file.Files.readString(first.toPath()));
    }

    @Test
    void incrementsTheSequenceWhenTheTimestampedDefectPathAlreadyExists() throws Exception {
        JsonFileTarget target = new JsonFileTarget("plant", tempDirectory, new ObjectMapper());
        LocalDateTime timestamp = LocalDateTime.of(2026, 12, 15, 15, 30, 0, 123_000_000);
        java.time.format.DateTimeFormatter stampFormat =
                java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmssSSS");
        String stamp = timestamp.format(stampFormat);
        java.nio.file.Files.writeString(target.defect().toPath(), "configured defect copy");
        java.nio.file.Files.writeString(new File(tempDirectory,
                "plant_defect_" + stamp + ".json").toPath(), "first timestamped copy");

        File next = target.nextDefectFile(timestamp);

        assertEquals("plant_defect_" + stamp + "_1.json", next.getName());
    }
}

