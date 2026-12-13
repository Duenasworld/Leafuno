package com.duenasworld.leafuno.application.dto;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Carries a watering confirmation and an optional user-selected watering date.
 * @implNote Requirement traceability: FA-11.
 */
public record PlantWateringConfirmationInput(
        String plantId,
        String updatedBy,
        Optional<LocalDate> lastWateringDate
) {}
