package com.duenasworld.leafuno.domain.errorHandling;

/**
 * Ordnet einem Eingabefeld einen sprachunabhängigen Validierungsfehler zu.
 */
public record ValidationError(String field, UserCode code) {
}