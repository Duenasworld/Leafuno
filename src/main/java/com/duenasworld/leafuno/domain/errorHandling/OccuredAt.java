package com.duenasworld.leafuno.domain.errorHandling;

/** Identifies the operation or application flow where a user message originated. */
public enum OccuredAt
{

    READ_FILE_FROM_START_CATALOG,


    SAVE_STORE_OWN_CATALOG_ENTRY,
    SAVE_STORE_NEW_PLANT_ENTRY,
    SAVE_STORE_NEW_LOCATION_ENTRY,

    LOAD_PLANTS,
    LOAD_LOCATIONS,
    LOAD_CATALOG,


}
