package com.duenasworld.leafuno.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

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
        assertEquals(new File(tempDirectory, "plant.tmp"), target.tmp());
        assertEquals(new File(tempDirectory, "plant_defect.json"), target.defect());
        assertNull(target.archiveFolder());
    }
}
