package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;

import java.time.LocalDate;
import java.util.List;

/**
 * Contains the values needed to create a plant from an application request.
 */
public record PlantCreateResult(
        Plant plant,
        List<UserMessage> userMessages
) {
}
