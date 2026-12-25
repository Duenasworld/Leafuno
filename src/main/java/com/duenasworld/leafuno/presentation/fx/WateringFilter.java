package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.domain.model.WateringStateReason;

/**
 * Statusfilter der Pflanzenliste.
 * Legt fest, welcher Giessstatus zu welchem Filter gehört.
 */
public enum WateringFilter {

    ALL,
    DUE,
    DUE_SOON;

    /**
     * Prüft, ob ein Giessstatus zu diesem Filter passt.
     * Fällig heisst: Giessen ist überfällig oder heute nötig.
     */
    public boolean matches(WateringStateReason reason) {

        return switch (this) {
            case ALL -> true;
            case DUE -> reason == WateringStateReason.OVERDUE
                    || reason == WateringStateReason.DUE_TODAY;
            case DUE_SOON -> reason == WateringStateReason.DUE_SOON;
        };
    }
}
