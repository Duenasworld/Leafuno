package com.duenasworld.leafuno.presentation.fx;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Language-Mapping: holt den Anzeigetext zu einem Tag aus messages*.properties.
 */
public final class DisplayTexts {

    private static ResourceBundle bundle = load(Locale.getDefault());

    /**
     * Kein Objekt nötig: die Klasse hat nur statische Methoden.
     */
    private DisplayTexts() {
    }

    /**
     * Stellt die Sprache um, z. B. Locale.FRENCH.
     */
    public static void setLocale(Locale locale) {
        bundle = load(locale);
    }

    /**
     * Bundle der aktuellen Sprache, für den FXMLLoader.
     */
    public static ResourceBundle bundle() {
        return bundle;
    }

    /**
     * Gibt den Text zum Schlüssel zurück, z. B. "suitability.SUITABLE" → "passt".
     */
    public static String text(String key) {
        try {
            return bundle.getString(key);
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

    private static ResourceBundle load(Locale locale) {
        return ResourceBundle.getBundle("messages", locale,
                ResourceBundle.Control.getNoFallbackControl(
                        ResourceBundle.Control.FORMAT_PROPERTIES));
    }
}
