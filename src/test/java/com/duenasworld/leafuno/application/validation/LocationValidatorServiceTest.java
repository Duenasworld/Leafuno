package com.duenasworld.leafuno.application.validation;

import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.ValidationError;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LocationValidatorServiceTest {

    private final LocationValidatorService validator = new LocationValidatorService();

    @Test
    void acceptsCreateWhenOptionalSpotNameIsMissing() {
        assertDoesNotThrow(() -> validator.validateCreateLocation(
                new LocationCreateInput(
                        "Living room", null, LightLevel.BRIGHT,
                        TemperatureLevel.NORMAL, null, "Patricia")));
    }

    @Test
    void reportsEachMissingRequiredCreateField() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateCreateLocation(
                        new LocationCreateInput(" ", null, null, null, null, "Patricia")));

        assertEquals(List.of(
                new ValidationError("locationName", UserCode.INPUT_DATA_MISSING),
                new ValidationError("lightLevel", UserCode.INPUT_DATA_MISSING),
                new ValidationError("temperatureLevel", UserCode.INPUT_DATA_MISSING)
        ), exception.getValidationErrors());
    }

    @Test
    void acceptsBothNamesAtFortyCharacters() {
        assertDoesNotThrow(() -> validator.validateCreateLocation(
                new LocationCreateInput(
                        "L".repeat(40), "S".repeat(40), LightLevel.BRIGHT,
                        TemperatureLevel.NORMAL, null, "Patricia")));
    }

    @Test
    void reportsOverlongLocationNameOnItsField() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateCreateLocation(
                        new LocationCreateInput(
                                "L".repeat(41), null, LightLevel.BRIGHT,
                                TemperatureLevel.NORMAL, null, "Patricia")));

        assertEquals(List.of(new ValidationError("locationName", UserCode.NAME_TOO_LONG)),
                exception.getValidationErrors());
    }

    @Test
    void reportsOverlongOptionalSpotNameOnItsField() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateCreateLocation(
                        new LocationCreateInput(
                                "Living room", "S".repeat(41), LightLevel.BRIGHT,
                                TemperatureLevel.NORMAL, null, "Patricia")));

        assertEquals(List.of(new ValidationError("spotName", UserCode.NAME_TOO_LONG)),
                exception.getValidationErrors());
    }

    @Test
    void reportsMissingUpdateIdAlongsideOtherInvalidFields() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateUpdateLocation(
                        new LocationUpdateDeleteInput(
                                " ", " ", null, null, null, null, "Patricia")));

        assertEquals(List.of(
                new ValidationError("id", UserCode.INPUT_DATA_MISSING),
                new ValidationError("locationName", UserCode.INPUT_DATA_MISSING),
                new ValidationError("lightLevel", UserCode.INPUT_DATA_MISSING),
                new ValidationError("temperatureLevel", UserCode.INPUT_DATA_MISSING)
        ), exception.getValidationErrors());
    }
}
