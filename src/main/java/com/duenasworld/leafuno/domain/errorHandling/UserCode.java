package com.duenasworld.leafuno.domain.errorHandling;

/**
 * Stable identifiers for messages that can be translated and presented to users.
 * These values are codes, not localized message text.
 *
 * @author Patricia Lüthi
 */
public enum UserCode {
    LOCATION_IN_USE,
    LOCATION_NOT_FOUND,

    PLANT_CATALOG_COULD_NOT_BE_READ,
    PLANT_CATALOG_NOT_FOUND,

    PLANT_NOT_FOUND,
    PLANT_SPECIES_NOT_FOUND,
    PLANT_LOCATION_NOT_FOUND,

    /** Catalogue loading and parsing problems. */
    CATALOG_NOT_FOUND,
    CATALOG_JSON_INVALID,
    CATALOG_STRUCTURE_INVALID,
    CATALOG_READ_FAILED,
    SPECIES_ENTRY_INVALID,

    SPECIES_ENTRY_NOT_FOUND,

    PLANT_SAVE_FAILED,
}
