package com.duenasworld.leafuno.domain.errorHandling;

import java.util.List;

public class ConflictException extends LeafunoException {

    private final List<String> relatedItems;

    public ConflictException(UserCode errorCode, Throwable cause) {
        this(errorCode, List.of(), cause);
    }

    public ConflictException(UserCode errorCode, List<String> relatedItems) {
        this(errorCode, relatedItems, null);
    }

    public ConflictException(UserCode errorCode) {
        this(errorCode, List.of(), null);
    }

    private ConflictException(
            UserCode errorCode,
            List<String> relatedItems,
            Throwable cause
    ) {
        super(List.of(errorCode), cause);
        this.relatedItems = List.copyOf(relatedItems);
    }

    public List<String> getRelatedItems() {
        return relatedItems;
    }
}