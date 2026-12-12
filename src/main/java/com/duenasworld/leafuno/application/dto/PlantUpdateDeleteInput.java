package com.duenasworld.leafuno.application.dto;

import java.time.LocalDate;

/** Carries the identifier and editable plant values for update or delete requests. */
public record PlantUpdateDeleteInput(
        String plantId,
        String personalName,
        String plantSpeciesId,
        String locationId,
        LocalDate lastWateredDate,
        String plantNotes,
        String updatedBy

) {
}
