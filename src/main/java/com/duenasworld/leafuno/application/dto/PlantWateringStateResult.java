package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.WateringStateResult;

import java.util.List;

/**
 * Returns the list of all plants and its next watering state information and the calculated date
 * @param results   contains the reocord WateringStateResult which in itself holds the Plant, the state and the date
 * @param userMessages  any messages or errors found while trying to figure out the next date
 * @implNote Requirement traceability: FA-10, FA-12, FA-19.
 */

public record PlantWateringStateResult(
        List<WateringStateResult> results,
        List<UserMessage> userMessages

) {
}
