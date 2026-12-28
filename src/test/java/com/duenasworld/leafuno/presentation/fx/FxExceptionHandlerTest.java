package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.ValidationError;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Prüft die Texte der Fehlermeldungen ohne JavaFX-Fenster. */
class FxExceptionHandlerTest {

    private final Locale originalLocale = DisplayTexts.bundle().getLocale();

    @BeforeEach
    void useEnglish() {
        DisplayTexts.setLocale(Locale.ENGLISH);
    }

    @AfterEach
    void restoreOriginalLocale() {
        DisplayTexts.setLocale(originalLocale);
    }

    @Test
    void showsTheLabelInsteadOfTheTechnicalFieldName() {
        assertEquals("Location name: The input data is incomplete",
                message(new ValidationError("locationName", UserCode.INPUT_DATA_MISSING)));
    }

    @Test
    void showsOneLinePerInvalidField() {
        assertEquals("""
                        Light level: The input data is incomplete
                        Temperature level: The input data is incomplete""",
                message(new ValidationError("lightLevel", UserCode.INPUT_DATA_MISSING),
                        new ValidationError("temperatureLevel", UserCode.INPUT_DATA_MISSING)));
    }

    @Test
    void hidesTheNameOfUnknownFields() {
        assertEquals("The input data is incomplete",
                message(new ValidationError("createdBy", UserCode.INPUT_DATA_MISSING)));
    }

    private static String message(ValidationError... errors) {
        return FxExceptionHandler.validationMessage(
                new ValidationException(List.of(errors)));
    }
}
