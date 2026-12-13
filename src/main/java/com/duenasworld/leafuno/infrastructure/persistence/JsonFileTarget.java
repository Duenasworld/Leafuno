package com.duenasworld.leafuno.infrastructure.persistence;

import tools.jackson.databind.ObjectMapper;

import java.io.File;

/**
 * Describes the base name, data folders, and JSON mapper for one persisted entity type.
 * Both {@link JsonFileStore} and {@link JsonFileLoad} use it to resolve the same files.
 * @implNote Requirement traceability: FA-15, FA-16, NFA-02, NFA-08, NFA-09.
 */
public record JsonFileTarget(String baseName, File folder, File archiveFolder, ObjectMapper mapper) {

    /** The one place that decides the file name.
     * @implNote Requirement traceability: FA-15, FA-16, NFA-02, NFA-09.
     */
    public File json() { return new File(folder, baseName + ".json"); }
    public File bak()  { return new File(folder, baseName + ".bak"); }
    public File tmp()  { return new File(folder, baseName + ".tmp"); }

    /** For reading only; no archive folder needed.
     * @implNote Requirement traceability: FA-15, NFA-09.
     */
    public JsonFileTarget(String baseName, File folder, ObjectMapper mapper) {
        this(baseName, folder, null, mapper);
    }
}
