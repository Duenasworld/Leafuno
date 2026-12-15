package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;

/**
 * Contains the values required to create a location from an application request.
 * @implNote Requirement traceability: FA-01.
 */
public record LocationCreateInput(
        String locationName,
        String spotName,
        LightLevel lightLevel,
        TemperatureLevel temperatureLevel,
        String locationNotes,
        String createdBy
) {
}
