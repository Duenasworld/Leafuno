package com.duenasworld.leafuno.infrastructure.persistence;

/**
 * Outcome of a change on a JsonEntityList.
 * @implNote Requirement traceability: FA-01, FA-02, FA-03, FA-04, FA-05, FA-06, FA-11, NFA-02.
 */
enum Outcome { DONE, NOT_FOUND, DUPLICATE, SAVE_FAILED }
