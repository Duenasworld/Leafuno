package com.duenasworld.leafuno.domain.errorHandling;

import java.util.List;

/**
 * Fasst mehrere Feldfehler zusammen.
 * Die Fehlercodes werden für die gemeinsame Behandlung zusätzlich gesammelt.
 */
public class ValidationException extends LeafunoException {

    private final List<ValidationError> validationErrors;

    public ValidationException(List<ValidationError> validationErrors) {
        super(
                validationErrors.stream()
                        .map(ValidationError::code)
                        .distinct()
                        .toList(),
                null
        );
        this.validationErrors = List.copyOf(validationErrors);
    }

    public List<ValidationError> getValidationErrors() {
        return validationErrors;
    }
}