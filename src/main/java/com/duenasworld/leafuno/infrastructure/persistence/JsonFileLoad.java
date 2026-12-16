package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;


/**
 * Reads a JSON array into typed entries and returns valid entries with recoverable warnings.
 *
 * <p>A missing file is treated as an empty first-start inventory. If the file
 * exists but the whole document cannot be read or is not a JSON array, the source
 * file is moved to a unique defect file and an empty result with a warning is returned. If
 * the primary file is missing but a backup exists, the backup is restored first. If
 * only an individual array entry cannot be converted, that entry is skipped and a
 * warning is returned with the valid entries.</p>
 *
 * @param <T> type represented by each JSON array entry
 * @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-02, NFA-09.
 */
public class JsonFileLoad<T> {

    private final JsonFileTarget target;
    private final Class<T> type;


    /**
     * Creates a loader for one JSON file and its entry type.
     *
     * @param target paths and JSON mapper for the file
     * @param type Java type to which each array entry is converted
     * @implNote Requirement traceability: FA-15, NFA-08.
     */
    protected JsonFileLoad(JsonFileTarget target, Class<T> type) {
        this.target = target;
        this.type = type;

    }

    /**
     * Reads the file and converts each array entry to the configured Java type.
     * A missing file returns an empty result without warnings. Invalid individual
     * entries are skipped and returned as warnings; a damaged or wrongly shaped
     * whole document is archived and returned as an empty result with a warning.
     *
     * @return valid entries and warnings for skipped entries
     * @throws StorageException if a backup cannot be restored or a damaged source cannot be archived
     * @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-02, NFA-09.
     */
    public synchronized LoadResult<T> load() {
        File json = target.json();

        if (!json.exists() && target.bak().exists()) {
            restoreBackup(json, target.bak());
        }
        if (!json.exists()) {
            return new LoadResult<>(List.of(), List.of());
        }

        try {
            return readEntries(json);
        } catch (DamagedFile damagedFile) {
            File defect = target.nextDefectFile();
            try {
                Files.move(json.toPath(), defect.toPath(), StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException | UnsupportedOperationException e) {
                throw new StorageException(UserCode.FILE_MOVE_ERROR, e);
            }
            return new LoadResult<>(List.of(),
                    List.of(new ApplicationWarning(damagedFile.code, defect.getName())));
        }
    }

    /** Reads a complete array and retains valid neighbors of individual invalid entries. */
    private LoadResult<T> readEntries(File json) {
        List<T> items = new ArrayList<>();
        List<ApplicationWarning> warnings = new ArrayList<>();
        JsonNode root;
        try {
            // Read a tree first so one invalid entry can be skipped without losing valid neighbors.
            root = target.mapper().readTree(json);
        } catch (JacksonException e) {
            throw new DamagedFile(UserCode.FILE_LOAD_ERROR_SOURCE_DAMAGED, e);
        }

        if (root == null || root.isMissingNode()) {
            throw new DamagedFile(UserCode.FILE_LOAD_ERROR_SOURCE_DAMAGED, null);
        }
        if (!root.isArray()) {
            throw new DamagedFile(UserCode.FILE_STRUCTURE_INVALID, null);
        }

        for (JsonNode node : root) {
            try {
                items.add(target.mapper().treeToValue(node, type));
            } catch (JacksonException e) {
                // Keep valid entries and identify the skipped one when its JSON has an ID.
                warnings.add(new ApplicationWarning(UserCode.FILE_ENTRY_INVALID,
                        node.path("id").asString("unbekannt")));
            }
        }
        return new LoadResult<>(items, warnings);
    }

    /**
     * Restores the last committed snapshot when the primary path is absent and a backup remains,
     * for example after an older two-step replacement was interrupted. Both files share a folder.
     */
    private void restoreBackup(File json, File backup) {
        try {
            Files.move(backup.toPath(), json.toPath(), StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException | UnsupportedOperationException e) {
            throw new StorageException(UserCode.FILE_MOVE_ERROR, e);
        }
    }

    /** Internal signal identifying a malformed whole document before it is archived. */
    private static final class DamagedFile extends RuntimeException {
        private final UserCode code;

        private DamagedFile(UserCode code, Throwable cause) {
            super(cause);
            this.code = code;
        }
    }
}
