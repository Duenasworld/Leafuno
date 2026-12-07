package com.duenasworld.leafuno.domain.errorHandling;

/**
 * Stable identifiers for messages that can be translated and presented to users.
 * These values are codes, not localized message text.
 *
 * @author Patricia Lüthi
 */
public enum UserCode {
    PLANT_NOT_FOUND,
    PLANT_SPECIES_NOT_FOUND,
    PLANT_LOCATION_NOT_FOUND,

    /** Loading of all relevant files at the beginning of the app */
    FILE_LOAD_FAILED_SOURCE_NOT_FOUND,
    FILE_LOAD_FAILED_SOURCE_DAMAGED,
    FILE_LOAD_FAILED,

    /** Catalogue loading and parsing problems. */
    CATALOG_NOT_FOUND,
    CATALOG_JSON_INVALID,
    CATALOG_STRUCTURE_INVALID,
    CATALOG_READ_FAILED,
    SPECIES_ENTRY_INVALID,

    SPECIES_ENTRY_NOT_FOUND,

    /** General folder access / read / create errors */
    FOLDER_CREATION_FAILED,
    FOLDER_ERROR_DRIVE_PATH_NOT_VALID,
    FOLDER_ERROR_NO_ACCESS_RIGHTS,
    FOLDER_ERROR_INVALID_SIGNS,
    FOLDER_IS_FILE,

    /** File handling issues
     */
    FILE_STRUCTURE_INVALID,
    FILE_ENTRY_INVALID,

    FILE_MOVE_FAILED,
    FILE_MOVE_FAILED_SOURCE_NOT_FOUND,
    FILE_MOVE_FAILED_TARGET_IS_PRESENT,

    FILE_RENAME_FAILED,
    FILE_RENAME_FAILED_SOURCE_NOT_FOUND,
    FILE_RENAME_FAILED_TARGET_IS_PRESENT,

    FILE_SAVE_FAILED,
    FILE_SAVE_FAILED_SOURCE_NOT_FOUND,
    FILE_SAVE_FAILED_TARGET_IS_PRESENT,

}
