package com.duenasworld.leafuno.domain.model;

import java.time.LocalDate;

/**
 * Verbindet eine Pflanze mit ihrem berechneten Giesszustand und dem empfohlenen Datum.
 * Das Datum kann bei unbekanntem Zustand fehlen.
 */
public record WateringStateResult(
        Plant plant,
        WateringStateReason reason,
        LocalDate nextWateringDate
) {
}
