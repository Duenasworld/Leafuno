package com.duenasworld.leafuno.infrastructure.persistence;


/**
 * Result of an add, replace or delete on a JsonEntityList.
 * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-04, FA-05, FA-06, FA-11, NFA-02.
 */
record ChangeResult(Outcome outcome) {
    /** @implNote Requirement traceability: FA-01, FA-04, FA-11, NFA-02. */
    static ChangeResult done() { return new ChangeResult(Outcome.DONE); }
    /** @implNote Requirement traceability: FA-02, FA-03, FA-05, FA-06, FA-11. */
    static ChangeResult notFound() { return new ChangeResult(Outcome.NOT_FOUND); }
    /** @implNote Requirement traceability: FA-01, FA-02, FA-04, FA-05. */
    static ChangeResult duplicate() { return new ChangeResult(Outcome.DUPLICATE); }
}
