package com.duenasworld.leafuno.domain.errorHandling;

import java.util.List;

/** Signals an unrecoverable application error using a language-neutral user error code. */
public class SystemException extends LeafunoException {

    private final String furtherInformation;

    public SystemException(UserCode errorCode, Throwable cause) {
        this(errorCode, null, cause);
    }

    public SystemException(UserCode errorCode, String furtherInformation) {
        this(errorCode, furtherInformation, null);
    }

    public SystemException(UserCode errorCode) {
        this(errorCode, null, null);
    }

    private SystemException(
            UserCode errorCode,
            String furtherInformation,
            Throwable cause
    ) {
        super(List.of(errorCode), cause);
        this.furtherInformation = furtherInformation;
    }

    public String getFurtherInformation() {
        return furtherInformation;
    }
}