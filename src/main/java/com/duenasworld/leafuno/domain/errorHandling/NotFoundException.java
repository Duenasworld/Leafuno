package com.duenasworld.leafuno.domain.errorHandling;

import java.util.List;

/**
 * Meldet, dass ein angeforderter Datensatz nicht vorhanden ist.
 * Der Fehlercode bestimmt die übersetzbare Meldung.
 */
public class NotFoundException extends LeafunoException {

    public NotFoundException(UserCode errorCode) {
        super(List.of(errorCode), null);
    }
}