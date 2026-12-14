package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;

/**
 * Carries the identifier and editable location values for update or delete requests.
 * @implNote Requirement traceability: FA-02, FA-03.
 */
public record LocationUpdateDeleteInput(
        String id,
        String locationName,
        String spotName,
        LightLevel lightLevel,
        TemperatureLevel temperatureLevel,
        String locationNotes,
        String updatedBy
) {
}
