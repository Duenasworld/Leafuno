package com.duenasworld.leafuno.presentation.fx;

import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Language-Mapping: holt den Anzeigetext zu einem Tag aus messages.properties.
 */
public final class DisplayTexts {

    private static final ResourceBundle BUNDLE = ResourceBundle.getBundle("messages");

    /**
     * Kein Objekt nötig: die Klasse hat nur statische Methoden.
     */
    private DisplayTexts() {

    }

    /**
     * Gibt den Text zum Schlüssel zurück, z. B. "suitability.SUITABLE" → "passt".
     */
    public static String text(String key) {
        try {
            return BUNDLE.getString(key);
        } catch (MissingResourceException exception) {
            return key;
        }
    }

    /**
     * Baut den Schlüssel aus Gruppe und Tag und gibt den Text zurück.
     */
    public static String text(String group, Enum<?> tag) {
        return text(group + "." + tag.name());
    }
}
