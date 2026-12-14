package com.duenasworld.leafuno.infrastructure.persistence;

import tools.jackson.databind.ObjectMapper;

import java.io.File;

/**
 * Describes the base name, data folders, and JSON mapper for one persisted entity type.
 * Both {@link JsonFileStore} and {@link JsonFileLoad} use it to resolve the same files.
 * The JSON, backup, temporary, and damaged-file paths are all derived from {@code baseName}
 * inside {@code folder}; the archive folder is used by stores to retain older backups.
 * A target created with the three-argument constructor is read-only and has no archive folder.
 *
 * @param baseName shared filename stem, without an extension
 * @param folder folder containing the active JSON and related files
 * @param archiveFolder folder for archived backups; may be {@code null} for read-only targets
 * @param mapper Jackson mapper used to read or write JSON
 * @implNote Requirement traceability: FA-15, FA-16, NFA-02, NFA-08, NFA-09.
 */
public record JsonFileTarget(String baseName, File folder, File archiveFolder, ObjectMapper mapper) {

    /** Resolves the main persisted JSON file.
     * @return {@code <baseName>.json} in {@code folder}
     * @implNote Requirement traceability: FA-15, FA-16, NFA-02, NFA-09.
     */
    public File json() { return new File(folder, baseName + ".json"); }
    /** @return {@code <baseName>.bak} in {@code folder}, the current rollback backup */
    public File bak()  { return new File(folder, baseName + ".bak"); }
    /** @return {@code <baseName>.tmp} in {@code folder}, the candidate file before replacement */
    public File tmp()  { return new File(folder, baseName + ".tmp"); }
    /** @return {@code <baseName>_defect.json} in {@code folder}, the designated damaged-file path */
    public File defect()  { return new File(folder, baseName + "_defect.json"); }

    /** Creates a target for reading where no backup archive folder is required.
     * @param baseName shared filename stem, without an extension
     * @param folder folder containing the JSON file
     * @param mapper Jackson mapper used to read JSON
     * @implNote Requirement traceability: FA-15, NFA-09.
     */
    public JsonFileTarget(String baseName, File folder, ObjectMapper mapper) {
        this(baseName, folder, null, mapper);
    }
}
