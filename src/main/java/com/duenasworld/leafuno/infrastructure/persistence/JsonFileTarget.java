package com.duenasworld.leafuno.infrastructure.persistence;

import tools.jackson.databind.ObjectMapper;

import java.io.File;

/**
 * Describes where one kind of entry is stored (file name, folders, mapper);
 * shared by {@link JsonFileStore} and {@link JsonFileLoad} so both use the same file.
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