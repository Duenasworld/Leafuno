package com.duenasworld.leafuno.infrastructure.persistence;

import tools.jackson.databind.ObjectMapper;

import java.io.File;

/**
 * Describes the base name, data folders, and JSON mapper for one persisted entity type.
 * Both {@link JsonFileStore} and {@link JsonFileLoad} use it to resolve the same files.
 */
public record JsonFileTarget(String baseName, File folder, File archiveFolder, ObjectMapper mapper) {

    /** The one place that decides the file name. */
    public File json() { return new File(folder, baseName + ".json"); }
    public File bak()  { return new File(folder, baseName + ".bak"); }
    public File tmp()  { return new File(folder, baseName + ".tmp"); }

    /** For reading only; no archive folder needed. */
    public JsonFileTarget(String baseName, File folder, ObjectMapper mapper) {
        this(baseName, folder, null, mapper);
    }
}
