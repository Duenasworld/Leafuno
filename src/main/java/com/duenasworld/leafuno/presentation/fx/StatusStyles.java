package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.domain.model.Suitability;
import com.duenasworld.leafuno.domain.model.WateringStateReason;
import javafx.scene.control.Label;

/**
 * Zentrale Zuordnung von Statuswerten
 * zu den entsprechenden CSS-Klassen.
 */
public final class StatusStyles {

    // Verhindert das Erstellen von Instanzen
    private StatusStyles() {
    }

    /**
     * Weist einem Label die passende Farbe
     * für den aktuellen Giessstatus zu.
     */
    public static void applyWatering(
            Label label,
            WateringStateReason reason) {

        String cssClass = switch (reason) {
            case NOT_DUE -> "status-ok";
            case DUE_SOON -> "status-info";
            case DUE_TODAY -> "status-warn";
            case OVERDUE -> "status-bad";
            case UNKNOWN -> "status-na";
        };

        applyStatusClass(label, cssClass);
    }

    /**
     * Weist einem Label die passende Farbe
     * für die Licht- oder Temperaturbewertung zu.
     */
    public static void applySuitability(
            Label label,
            Suitability suitability) {

        String cssClass = switch (suitability) {
            case SUITABLE -> "status-ok";
            case PARTIALLY_SUITABLE -> "status-warn";
            case NOT_SUITABLE -> "status-bad";
            case NOT_ASSESSED -> "status-na";
        };

        applyStatusClass(label, cssClass);
    }

    /**
     * Entfernt vorherige Statusfarben und
     * fügt die aktuelle CSS-Klasse hinzu.
     */
    private static void applyStatusClass(
            Label label,
            String cssClass) {

        var classes = label.getStyleClass();

        // Vorherige Statusfarben entfernen
        classes.removeAll(
                "status-ok",
                "status-info",
                "status-warn",
                "status-bad",
                "status-na"
        );

        // Neue Statusfarbe hinzufügen
        classes.add(cssClass);
    }
}