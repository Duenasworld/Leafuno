package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;

import java.util.List;

/**
 * Contains the values needed to create a location from an application request.
 */
public record LocationCreateResult(
        Location location,
        List<UserMessage> userMessages
) {
}
