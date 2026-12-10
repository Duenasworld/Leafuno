package com.duenasworld.leafuno.application.dto;

import java.time.LocalDate;
import java.util.Optional;

public record PlantWateringConfirmationInput(
        String plantId,
        String updatedBy,
        Optional<LocalDate> lastWateringDate
) {}
