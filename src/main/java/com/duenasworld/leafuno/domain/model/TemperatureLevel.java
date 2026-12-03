package com.duenasworld.leafuno.domain.model;

/**
 * Describes a manually selected temperature category used for plant
 * requirements and location conditions.
 *
 * @author Patricia Lüthi
 */
public enum TemperatureLevel {
    /** A location selected as cool. */
    COOL,

    /** A location selected as having a typical indoor temperature. */
    NORMAL,

    /** A location selected as warm. */
    WARM
}
