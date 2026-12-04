package com.duenasworld.leafuno.domain.model;

/**
 * Describes how well one assessed location condition matches a plant requirement.
 *
 * @author Patricia Lüthi
 */
public enum Suitability {
    /** The assessed location condition matches the plant requirement. */
    SUITABLE,

    /** The assessed location condition differs by one level. */
    PARTIALLY_SUITABLE,

    /** The assessed location condition differs by two or more levels. */
    NOT_SUITABLE,

    /** The assessment could not be performed because required data is missing. */
    NOT_ASSESSED

}
