package com.duenasworld.leafuno.domain.errorHandling;

import java.util.List;

/**
 * Gemeinsame Basisklasse für erwartbare Anwendungsfehler.
 * Sie transportiert sprachunabhängige Fehlercodes und bei Bedarf die technische Ursache.
 */
public abstract class LeafunoException extends RuntimeException {

    private final List<UserCode> errorCodes;

    protected LeafunoException(List<UserCode> errorCodes, Throwable cause) {
        super(errorCodes.toString(), cause);
        this.errorCodes = List.copyOf(errorCodes);
    }

    public List<UserCode> getErrorCodes() {
        return errorCodes;
    }
}