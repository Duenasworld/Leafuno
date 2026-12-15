package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

import java.io.File;
import java.util.ArrayList;
import java.util.List;


/**
 * Reads a JSON array into typed entries and returns valid entries with recoverable warnings.
 *
 * <p>A missing file is treated as an empty first-start inventory. If the file
 * exists but the whole document cannot be read or is not a JSON array, loading
 * fails with {@link StorageException}. If only an individual array entry cannot
 * be converted, that entry is skipped and a warning is returned with the valid
 * entries. This loader does not repair or archive a damaged source file. In particular,
 * the configured {@link JsonFileTarget#defect()} path is not used by this class.</p>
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
     * whole document throws a storage exception.
     *
     * @return valid entries and warnings for skipped entries
     * @throws StorageException if the whole file cannot be read or is not a JSON array
     * @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-02, NFA-09.
     */
    public synchronized LoadResult<T> load() {
        List<T> items = new ArrayList<>();
        List<ApplicationWarning> warnings = new ArrayList<>();
        File json = target.json();

        if (!json.exists()) {
            return new LoadResult<>(items, warnings);
        }
        try {
            // Read a tree first so one invalid entry can be skipped without losing valid neighbors.
            JsonNode root = target.mapper().readTree(json);
            if (root == null || root.isMissingNode()) {
                throw new StorageException(UserCode.FILE_LOAD_ERROR_SOURCE_DAMAGED, null);
            }
            if (!root.isArray()) {
                throw new StorageException(UserCode.FILE_STRUCTURE_INVALID, null);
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
        } catch (JacksonException e) {
            throw new StorageException(UserCode.FILE_LOAD_ERROR, e);
        }
        return new LoadResult<>(items, warnings);
    }
}
