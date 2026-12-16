package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.domain.model.Suitability;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DisplayTextsTest {

    private final Locale originalLocale = DisplayTexts.bundle().getLocale();

    @AfterEach
    void restoreOriginalLocale() {
        DisplayTexts.setLocale(originalLocale);
    }

    @Test
    void resolvesTextsFromTheSelectedLanguage() {
        DisplayTexts.setLocale(Locale.ENGLISH);

        assertEquals("suitable", DisplayTexts.text("suitability", Suitability.SUITABLE));
        assertEquals(Locale.ENGLISH, DisplayTexts.bundle().getLocale());
    }

    @Test
    void returnsTheKeyWhenNoTranslationExists() {
        DisplayTexts.setLocale(Locale.FRENCH);

        assertEquals("missing.translation.key", DisplayTexts.text("missing.translation.key"));
    }

    @Test
    void loadsTheDefaultLanguageBundle() {
        ResourceBundle bundle = DisplayTexts.bundle();

        assertNotNull(bundle);
        assertEquals("passt", DisplayTexts.text("suitability.SUITABLE"));
    }
}

