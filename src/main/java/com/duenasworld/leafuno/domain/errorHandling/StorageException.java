package com.duenasworld.leafuno.domain.errorHandling;

import java.util.List;

public class StorageException extends LeafunoException {

    public StorageException(UserCode errorCode, Throwable cause) {
        super(List.of(errorCode), cause);
    }
}