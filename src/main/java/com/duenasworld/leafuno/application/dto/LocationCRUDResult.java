package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;

import java.util.List;

/**
 * Returns the affected location together with any user-facing messages from the operation.
 */
public record LocationCRUDResult(
        Location location,
        List<UserMessage> userMessages
) {
}
