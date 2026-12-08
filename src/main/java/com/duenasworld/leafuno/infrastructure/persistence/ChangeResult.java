package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import java.util.List;

/** Result of an add, replace or delete on a JsonEntityList. */
record ChangeResult(Outcome outcome, List<UserMessage> messages) {
    static ChangeResult done() { return new ChangeResult(Outcome.DONE, List.of()); }
    static ChangeResult notFound() { return new ChangeResult(Outcome.NOT_FOUND, List.of()); }
    static ChangeResult duplicate() { return new ChangeResult(Outcome.DUPLICATE, List.of()); }
    static ChangeResult saveFailed(List<UserMessage> messages) {
        return new ChangeResult(Outcome.SAVE_FAILED, messages);
    }
}