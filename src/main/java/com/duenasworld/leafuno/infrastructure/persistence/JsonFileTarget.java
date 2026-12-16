package com.duenasworld.leafuno.infrastructure.persistence;

import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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

    private static final DateTimeFormatter DEFECT_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmssSSS");

    /** Resolves the main persisted JSON file.
     * @return {@code <baseName>.json} in {@code folder}
     * @implNote Requirement traceability: FA-15, FA-16, NFA-02, NFA-09.
     */
    public File json() { return new File(folder, baseName + ".json"); }

    /** @return {@code <baseName>.bak} in {@code folder}, the last primary-file snapshot */
    public File bak()  { return new File(folder, baseName + ".bak"); }

    /** @return {@code <baseName>.tmp} in {@code folder}, the candidate file before replacement */
    public File tmp()  { return new File(folder, baseName + ".tmp"); }

    /** @return {@code <baseName>.bak.tmp}, used while preparing a new backup */
    public File backupTmp() { return new File(folder, baseName + ".bak.tmp"); }

    /** @return {@code <baseName>_defect.json} in {@code folder}, the designated damaged-file path */
    public File defect()  { return new File(folder, baseName + "_defect.json"); }

    /**
     * Returns the configured defect path if it is unused, otherwise a timestamped unused path.
     * This keeps a later damaged file from replacing an earlier recovery copy.
     * @return a currently unused path for a damaged-file copy
     * @implNote Requirement traceability: FA-18.
     */
    public File nextDefectFile() {
        return nextDefectFile(LocalDateTime.now());
    }

    /**
     * Resolves an unused damaged-file path for the supplied timestamp.
     * Keeping the timestamp explicit makes collision naming deterministic to verify.
     * @param now timestamp used when the configured defect path is already occupied
     * @return the configured or timestamped unused defect path
     */
    File nextDefectFile(LocalDateTime now) {
        File configured = defect();
        if (!configured.exists()) return configured;

        String stamp = now.format(DEFECT_STAMP);
        File candidate = new File(folder, baseName + "_defect_" + stamp + ".json");
        int sequence = 1;
        while (candidate.exists()) {
            candidate = new File(folder, baseName + "_defect_" + stamp + "_" + sequence++ + ".json");
        }
        return candidate;
    }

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
