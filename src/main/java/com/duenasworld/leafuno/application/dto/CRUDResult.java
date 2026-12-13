package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;

import java.util.List;

/**
 * Returns the affected entity together with any user-facing messages from the operation.
 * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-04, FA-05, FA-06, FA-11, FA-19.
 */
public record CRUDResult<T>(
        T entity,
        List<UserMessage> userMessages
) {
}
