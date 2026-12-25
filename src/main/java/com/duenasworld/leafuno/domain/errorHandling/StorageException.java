package com.duenasworld.leafuno.domain.errorHandling;

import java.util.List;

/**
 * Kennzeichnet einen Fehler beim Zugriff auf die persistierten Daten.
 * Die ursprüngliche Ausnahme bleibt als Ursache erhalten.
 */
public class StorageException extends LeafunoException {

    public StorageException(UserCode errorCode, Throwable cause) {
        super(List.of(errorCode), cause);
    }
}