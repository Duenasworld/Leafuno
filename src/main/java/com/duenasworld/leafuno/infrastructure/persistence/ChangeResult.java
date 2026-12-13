package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import java.util.List;

/**
 * Result of an add, replace or delete on a JsonEntityList.
 * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-04, FA-05, FA-06, FA-11, NFA-02.
 */
record ChangeResult(Outcome outcome, List<UserMessage> messages) {
    /** @implNote Requirement traceability: FA-01, FA-04, FA-11, NFA-02. */
    static ChangeResult done() { return new ChangeResult(Outcome.DONE, List.of()); }
    /** @implNote Requirement traceability: FA-02, FA-03, FA-05, FA-06, FA-11. */
    static ChangeResult notFound() { return new ChangeResult(Outcome.NOT_FOUND, List.of()); }
    /** @implNote Requirement traceability: FA-01, FA-02, FA-04, FA-05. */
    static ChangeResult duplicate() { return new ChangeResult(Outcome.DUPLICATE, List.of()); }
    /** @implNote Requirement traceability: FA-16, NFA-02, FA-19. */
    static ChangeResult saveFailed(List<UserMessage> messages) {
        return new ChangeResult(Outcome.SAVE_FAILED, messages);
    }
}
