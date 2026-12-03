package com.duenasworld.leafuno.domain.model;

/**
 * Identifies why a light or temperature assessment produced its result.
 * The presentation layer maps each reason to a user-facing message in the
 * selected language.
 *
 * @author Patricia Lüthi
 */

public enum AssessmentReason {

    /** The plant species has no light requirement. */
    NO_LIGHT_REQUIREMENT,

    /** The location has no selected light level. */
    NO_LOCATION_LIGHT_REQUIREMENT,

    /** The location is at least two light levels darker than the requirement. */
    LIGHT_LEVEL_TOO_DARK,

    /** The location is one light level darker than the requirement. */
    LIGHT_ONE_LEVEL_TOO_DARK,

    /** The location's light level matches the requirement. */
    LIGHT_LEVEL_MATCH,

    /** The location is one light level brighter than the requirement. */
    LIGHT_ONE_LEVEL_TOO_BRIGHT,

    /** The location is at least two light levels brighter than the requirement. */
    LIGHT_LEVEL_TOO_BRIGHT,

    /** The plant species has no temperature requirement. */
    NO_TEMPERATURE_REQUIREMENT,

    /** The location has no selected temperature level. */
    NO_LOCATION_TEMPERATURE_LEVEL,

    /** The location is at least two temperature levels cooler than the requirement. */
    TEMPERATURE_LEVEL_TOO_COLD,

    /** The location is one temperature level cooler than the requirement. */
    TEMPERATURE_ONE_LEVEL_TOO_COLD,

    /** The location's temperature level matches the requirement. */
    TEMPERATURE_LEVEL_MATCH,

    /** The location is one temperature level warmer than the requirement. */
    TEMPERATURE_ONE_LEVEL_TOO_WARM,

    /** The location is at least two temperature levels warmer than the requirement. */
    TEMPERATURE_LEVEL_TOO_WARM,

    /** General Error */

    /** Location is not present for the selected plant */
    PLANT_LOCATION_NOT_FOUND,

    /** PlantSpecies is not present for the selected plant */
    PLANT_SPECIES_NOT_FOUND
}
