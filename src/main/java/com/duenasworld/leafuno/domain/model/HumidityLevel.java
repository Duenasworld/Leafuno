package com.duenasworld.leafuno.domain.model;

/**
 * Describes a manually selected humidity category used for plant

 *
 * @author Patricia Lüthi
 */
public enum HumidityLevel {
    /** A location selected as dry. */
    LOW,

    /** A location selected as having a typical indoor humidity. */
    MODERATE,

    /** A location selected as highly humid. */
    HIGH,

    /** Currently HumidityLevel is not mandatory, therefore, this value is set when not defined */
    NOT_SPECIFIED
}
