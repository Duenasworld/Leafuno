package com.duenasworld.leafuno.infrastructure.web;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Prüft, dass die Web-Ansicht nur vorhandene Anzeigetexte verwendet. */
class WebViewTextsTest {

    private static final List<String> WEB_FILES = List.of(
            "/static/index.html", "/static/js/app.js",
            "/static/js/catalog.js", "/static/js/view.js");

    // Vollständige Schlüssel wie "ui.web.reload", ohne zusammengesetzte
    private static final Pattern TEXT_KEY =
            Pattern.compile("\"((?:ui|reason|wateringStateReason)\\.[A-Za-z_.]+[A-Za-z_])\"");

    private final TranslationController translations = new TranslationController();

    @ParameterizedTest
    @ValueSource(strings = {"de", "en", "fr", "it"})
    void everyTextOfTheWebViewIsTranslated(String language) throws IOException {
        Map<String, String> texts = translations.getTranslations(language);
        Set<String> usedKeys = usedKeys();
        Set<String> missingKeys = new TreeSet<>(usedKeys);

        missingKeys.removeAll(texts.keySet());

        assertFalse(usedKeys.isEmpty());
        assertEquals(Set.of(), missingKeys);
    }

    private static Set<String> usedKeys() throws IOException {
        Set<String> keys = new TreeSet<>();

        for (String file : WEB_FILES) {
            try (InputStream stream = WebViewTextsTest.class.getResourceAsStream(file)) {
                assertNotNull(stream, file);

                Matcher matcher = TEXT_KEY.matcher(
                        new String(stream.readAllBytes(), StandardCharsets.UTF_8));

                while (matcher.find()) {
                    keys.add(matcher.group(1));
                }
            }
        }
        return keys;
    }
}
