package com.duenasworld.leafuno.domain.errorHandling;

import java.util.List;

public class NotFoundException extends LeafunoException {

    public NotFoundException(UserCode errorCode) {
        super(List.of(errorCode), null);
    }
}