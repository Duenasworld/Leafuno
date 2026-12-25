package com.duenasworld.leafuno.presentation.fx;

/**
 * Bildnachweis zum Foto einer Pflanzenart.
 * Die Angaben stammen aus der Datei credits.json.
 */
public record SpeciesImageCredit(
        String title,
        String author,
        String license,
        String licenseUrl,
        String source,
        String changes) {
}
