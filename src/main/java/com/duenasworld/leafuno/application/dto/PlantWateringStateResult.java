package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.model.WateringStateResult;

import java.util.List;

/**
 * Returns watering states and non-fatal warnings for plants that could not be assessed.
 * @param results calculated watering states
 * @param warnings non-fatal reasons why one or more watering states could not be calculated
 * @implNote Requirement traceability: FA-10, FA-12, FA-19.
 */

public record PlantWateringStateResult(
        List<WateringStateResult> results,
        List<ApplicationWarning> warnings

) {
    public PlantWateringStateResult {
        results = List.copyOf(results);
        warnings = List.copyOf(warnings);
    }
}
