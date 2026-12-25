package com.duenasworld.leafuno.infrastructure.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeMap;

/**
 * Liefert die Nachrichtentexte für Deutsch, Englisch, Französisch und Italienisch als Schlüssel-Wert-Paare.
 * Nicht unterstützte Sprachcodes werden mit HTTP 400 abgewiesen.
 */
@RestController
@RequestMapping("/translations")
public class TranslationController {

    private static final Set<String> SUPPORTED_LANGUAGES =
            Set.of("de", "en", "fr", "it");

    @GetMapping("/{language}")
    public Map<String, String> getTranslations(
            @PathVariable String language
    ) {
        if (!SUPPORTED_LANGUAGES.contains(language)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported language"
            );
        }

        ResourceBundle bundle = ResourceBundle.getBundle(
                "messages",
                Locale.forLanguageTag(language),
                ResourceBundle.Control.getNoFallbackControl(
                        ResourceBundle.Control.FORMAT_PROPERTIES
                )
        );

        Map<String, String> translations = new TreeMap<>();

        for (String key : bundle.keySet()) {
            translations.put(key, bundle.getString(key));
        }

        return translations;
    }
}