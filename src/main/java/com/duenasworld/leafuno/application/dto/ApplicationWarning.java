package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.errorHandling.UserCode;

/** A non-fatal, machine-readable warning returned with a successful application result. */
public record ApplicationWarning(UserCode code, String context) {
    public ApplicationWarning {
        if (code == null) {
            throw new IllegalArgumentException("Warning code must not be null");
        }
    }

    public ApplicationWarning(UserCode code) {
        this(code, null);
    }
}
