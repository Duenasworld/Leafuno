package com.duenasworld.leafuno.domain.errorHandling;

/**
 * Stable identifiers for messages that can be translated and presented to users.
 * These values are codes, not localized message text.
 *
 * @author Patricia Lüthi
 */
public enum UserCode {
    PLANT_NOT_FOUND,
    PLANT_LOCATION_NOT_FOUND,
    PLANT_ALREADY_DELETED,
    PLANT_NAME_ALREADY_USED,

    LOCATION_NOT_FOUND,
    LOCATION_ALREADY_DELETED,
    LOCATION_HAS_STILL_PLANTS,
    LOCATION_NAME_ALREADY_USED,

    PLANT_SPECIES_NOT_FOUND,
    PLANT_SPECIES_DELETED,

    /** Catalogue loading and error handling */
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

    /** File handling issues */
    FILE_STRUCTURE_INVALID,
    FILE_ENTRY_INVALID,

    FILE_LOAD_ERROR,
    FILE_LOAD_ERROR_SOURCE_NOT_FOUND,
    FILE_LOAD_ERROR_SOURCE_DAMAGED,

    FILE_MOVE_ERROR,
    FILE_MOVE_ERROR_SOURCE_NOT_FOUND,
    FILE_MOVE_ERROR_TARGET_IS_PRESENT,

    FILE_RENAME_ERROR,
    FILE_RENAME_ERROR_SOURCE_NOT_FOUND,
    FILE_RENAME_ERROR_TARGET_IS_PRESENT,

    FILE_SAVE_ERROR,
    FILE_SAVE_ERROR_SOURCE_NOT_FOUND,
    FILE_SAVE_ERROR_TARGET_IS_PRESENT,

    /** Errors which can occur duing calculating and updating the next/last watering date */
    WATERING_STATE_SPECIES_NOT_FOUND,
    WATERING_STATE_LOCATION_NOT_FOUND,

    /** record validation mandatory input missing */
    INPUT_DATA_MISSING,
    LAST_WATERED_DATE_ERROR,
    NAME_TOO_LONG,
    LIGHTLEVEL_MISSING,
    TEMPERATURELEVEL_MISSING

}
