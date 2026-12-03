package com.duenasworld.leafuno.domain.errorHandling;

public enum UserCode {
    LOCATION_IN_USE,
    LOCATION_NOT_FOUND,

    PLANT_CATALOG_COULD_NOT_BE_READ,
    PLANT_CATALOG_NOT_FOUND,

    PLANT_NOT_FOUND,
    PLANT_SPECIES_NOT_FOUND,
    PLANT_LOCATION_NOT_FOUND,

    /** errors which can occur while reading json plant species catalogue */
    CATALOG_NOT_FOUND,
    CATALOG_JSON_INVALID,
    CATALOG_STRUCTURE_INVALID,
    CATALOG_READ_FAILED,
    SPECIES_ENTRY_INVALID,

    SPECIES_ENTRY_NOT_FOUND,

    PLANT_SAVE_FAILED,
}
