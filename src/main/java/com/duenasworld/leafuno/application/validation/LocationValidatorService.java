package com.duenasworld.leafuno.application.validation;

import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.ValidationError;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates location input for create, update, and delete use cases.
 *
 * <p>The validator checks request values only. It does not query repositories to
 * determine whether a location ID exists; that is a {@code LocationService}
 * responsibility. It collects all detected input errors and throws one
 * {@link ValidationException}. Each {@link ValidationError} carries a field key
 * and stable {@link UserCode}, allowing the presentation layer to show all
 * detected field errors. The error-code text is localized; the current JavaFX
 * handler still displays the field key as supplied.</p>
 */
@Service
public class LocationValidatorService {

    private static final int MAX_NAME_LENGTH = 40;

    /**
     * Validates values submitted when creating a location.
     *
     * <p>{@code locationName}, {@code lightLevel}, {@code temperatureLevel}, and
     * {@code createdBy} are required. {@code spotName} and location notes are
     * optional. The location name is limited to 40 characters; a supplied spot
     * name has the same limit. This method does not check duplicate names or
     * whether referenced data exists.</p>
     *
     * @param input create request to validate
     * @throws ValidationException when one or more input values are invalid
     */
    public void validateCreateLocation(LocationCreateInput input) {
        List<ValidationError> errors = new ArrayList<>();

        validateLocationValues(
                input.locationName(),
                input.spotName(),
                input.lightLevel(),
                input.temperatureLevel(),
                input.createdBy(),
                "createdBy",
                errors
        );

        throwIfInvalid(errors);
    }

    /**
     * Validates values submitted when updating a location.
     *
     * <p>The ID, location name, light and temperature levels, and updating user
     * are required. The spot name remains optional. Both supplied names are
     * limited to 40 characters. This checks that the ID is present, not that a
     * location with that ID exists.</p>
     *
     * @param input update request to validate
     * @throws ValidationException when one or more input values are invalid
     */
    public void validateUpdateLocation(LocationUpdateDeleteInput input) {
        List<ValidationError> errors = new ArrayList<>();

        validateRequired("id", input.id(), errors);
        validateLocationValues(
                input.locationName(),
                input.spotName(),
                input.lightLevel(),
                input.temperatureLevel(),
                input.updatedBy(),
                "updatedBy",
                errors
        );

        throwIfInvalid(errors);
    }

    /**
     * Validates the values needed to delete a location.
     *
     * <p>The ID and updating user are required. Whether the location exists and
     * whether plants still refer to it are checked by {@code LocationService},
     * not by this validator.</p>
     *
     * @param input delete request to validate
     * @throws ValidationException when one or more input values are invalid
     */
    public void validateDeleteLocation(LocationUpdateDeleteInput input) {
        List<ValidationError> errors = new ArrayList<>();

        validateRequired("id", input.id(), errors);
        validateRequired("updatedBy", input.updatedBy(), errors);

        throwIfInvalid(errors);
    }

    /**
     * Applies checks shared by create and update: required location name, audit
     * user, light level, and temperature level; then the name-length rules.
     * Null enum values are invalid; a non-null value is already constrained to
     * one of that enum's constants by Java's type system.
     */
    private void validateLocationValues(
            String locationName,
            String spotName,
            LightLevel lightLevel,
            TemperatureLevel temperatureLevel,
            String user,
            String userField,
            List<ValidationError> errors
    ) {
        validateRequired("locationName", locationName, errors);
        validateRequired(userField, user, errors);

        validateNameLength("locationName", locationName, errors);
        validateOptionalNameLength("spotName", spotName, errors);

        validateRequired("lightLevel", lightLevel, errors);
        validateRequired("temperatureLevel", temperatureLevel, errors);
    }

    /**
     * Adds an {@code INPUT_DATA_MISSING} error when a value is null or, for a
     * string, empty or whitespace-only. Non-string values such as enums are
     * required only to be non-null.
     */
    private void validateRequired(
            String field,
            Object value,
            List<ValidationError> errors
    ) {
        boolean missing = value == null
                || (value instanceof String text && text.isBlank());

        if (missing) {
            errors.add(new ValidationError(field, UserCode.INPUT_DATA_MISSING));
        }
    }

    /** Adds a {@code NAME_TOO_LONG} error for a nonblank required name over 40 characters. */
    private void validateNameLength(
            String field,
            String name,
            List<ValidationError> errors
    ) {
        if (name != null && !name.isBlank() && name.length() > MAX_NAME_LENGTH) {
            errors.add(new ValidationError(field, UserCode.NAME_TOO_LONG));
        }
    }

    /**
     * Checks the optional spot name only when a nonblank value was supplied.
     * Null, empty, and whitespace-only values mean “no spot name” and are allowed.
     */
    private void validateOptionalNameLength(
            String field,
            String name,
            List<ValidationError> errors
    ) {
        if (name != null && !name.isBlank() && name.length() > MAX_NAME_LENGTH) {
            errors.add(new ValidationError(field, UserCode.NAME_TOO_LONG));
        }
    }

    /** Throws one exception containing every collected error; does nothing for an empty list. */
    private void throwIfInvalid(List<ValidationError> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
