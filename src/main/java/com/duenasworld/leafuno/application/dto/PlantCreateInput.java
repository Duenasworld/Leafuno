package com.duenasworld.leafuno.application.dto;

import java.time.LocalDate;

/**
 * Contains the values required to create a plant from an application request.
 * @implNote Requirement traceability: FA-04.
 */
public record PlantCreateInput(
        String personalName,
        String plantSpeciesId,
        String locationId,
        LocalDate lastWateredDate,
        String plantNotes,
        String createdBy

) {
}
