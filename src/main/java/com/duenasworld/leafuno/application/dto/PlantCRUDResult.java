package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;

import java.util.List;

/**
 * Returns the affected plant together with any user-facing messages from the operation.
 */
public record PlantCRUDResult(
        Plant plant,
        List<UserMessage> userMessages
) {
}
