package com.duenasworld.leafuno.domain.model;

/**
 * Beschreibt den berechneten Giesszustand einer Pflanze.
 * UNKNOWN wird verwendet, wenn kein verlässlicher Zustand berechnet werden kann.
 */
public enum WateringStateReason {

    OVERDUE,
    DUE_TODAY,
    DUE_SOON,
    NOT_DUE,
    UNKNOWN
}
