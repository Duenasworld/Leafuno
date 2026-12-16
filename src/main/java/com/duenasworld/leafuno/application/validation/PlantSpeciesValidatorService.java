package com.duenasworld.leafuno.application.validation;

import com.duenasworld.leafuno.application.dto.PlantSpeciesCreateInput;
import com.duenasworld.leafuno.application.dto.PlantSpeciesUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.ValidationError;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import com.duenasworld.leafuno.domain.model.*;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Validates create, update, and delete requests for plant species catalogue entries.
 *
 * <p>This class checks request values and collects all detected field errors. It does
 * not persist catalogue entries or decide whether a species name is unique. If any
 * input errors are found, one {@link ValidationException} is thrown with all errors.</p>
 * @implNote Requirement traceability: SFA-01.
 */
@Service
public class PlantSpeciesValidatorService {

    private static final int MAX_NAME_LENGTH = 40;

    /**
     * Validates the values submitted to create a plant species.
     *
     * <p>The common name, botanical name, user, light level, temperature level, and
     * positive base watering interval are required. Synonyms and sources may be
     * omitted; when entries are supplied, their required fields are checked. The
     * common and botanical names are limited to 40 characters. Family is optional
     * and, when supplied, is also limited to 40 characters. Humidity is optional and
     * is not checked by this validator.</p>
     *
     * @param input values submitted for the new catalogue entry
     * @throws ValidationException when one or more input values are invalid
     * @implNote Requirement traceability: SFA-01.
     */
    public void validateCreatePlantSpecies(PlantSpeciesCreateInput input) {
        List<ValidationError> errors = new ArrayList<>();

        validatePlantSpeciesValues(
                input.name(),
                input.botanicalName(),
                input.synonyms(),
                input.family(),
                input.lightLevel(),
                input.temperatureLevel(),
                input.baseIntervalDays(),
                input.userName(),
                input.sources(),
                errors

        );

        throwIfInvalid(errors);
    }

    /**
     * Validates the values submitted to update a plant species.
     *
     * <p>The species ID must be present. The editable values follow the same rules as
     * creation: required names, user, light and temperature levels, a positive base
     * watering interval, and optional synonym and source lists whose supplied entries
     * must be complete. This method checks that the ID is present; the operation that
     * performs the update is responsible for checking whether that ID exists.</p>
     *
     * @param input species ID and proposed replacement values
     * @throws ValidationException when one or more input values are invalid
     * @implNote Requirement traceability: SFA-01.
     */
    public void validateUpdatePlantSpecies(PlantSpeciesUpdateDeleteInput input) {
        List<ValidationError> errors = new ArrayList<>();

        validateRequired("plantSpeciesId", input.plantSpeciesId(), errors);
        validatePlantSpeciesValues(
                input.name(),
                input.botanicalName(),
                input.synonyms(),
                input.family(),
                input.lightLevel(),
                input.temperatureLevel(),
                input.baseIntervalDays(),
                input.userName(),
                input.sources(),
                errors

        );

        throwIfInvalid(errors);
    }

    /**
     * Validates the values required to request deletion of a plant species.
     *
     * <p>The species ID and user making the request must be nonblank. This method
     * checks only those input values; it does not check whether the species exists or
     * whether other data still refers to it.</p>
     *
     * @param input species ID and user making the delete request
     * @throws ValidationException when one or more input values are invalid
     * @implNote Requirement traceability: SFA-01.
     */
    public void validateDeletePlantSpecies(PlantSpeciesUpdateDeleteInput input) {
        List<ValidationError> errors = new ArrayList<>();

        validateRequired("plantSpeciesId", input.plantSpeciesId(), errors);
        validateRequired("updatedBy", input.userName(), errors);

        throwIfInvalid(errors);
    }

    /**
     * Applies the checks shared by create and update requests.
     *
     * <p>It checks required species names, user, light and temperature levels, the
     * positive base interval, name lengths, and the supplied synonym and source
     * entries. The humidity level is intentionally not part of this helper because
     * it is optional.</p>
     *
     * @param name common plant name
     * @param botanicalName accepted botanical name
     * @param synonyms optional synonym entries
     * @param family optional plant family
     * @param lightLevel required light requirement
     * @param temperatureLevel required temperature requirement
     * @param baseIntervalDays required positive watering interval in days
     * @param userName user responsible for the request
     * @param sources optional source entries
     * @param errors list to which detected validation errors are added
     */
    private void validatePlantSpeciesValues(
            String name,
            String botanicalName,
            List<PlantSpeciesSynonyms> synonyms,
            String family,
            LightLevel lightLevel,
            TemperatureLevel temperatureLevel,
            Integer baseIntervalDays,
            String userName,
            List<PlantSpeciesSource> sources,
            List<ValidationError> errors
    ) {
        validateRequired("name", name, errors);
        validateRequired("botanicalName", botanicalName, errors);
        validateRequired("userName", userName, errors);

        validateRequired("lightLevel", lightLevel, errors);
        validateRequired("temperatureLevel", temperatureLevel, errors);

        validatePositiveNumber("baseIntervalDays", baseIntervalDays, errors);

        validateNameLength("name", name, errors);
        validateNameLength("botanicalName", botanicalName, errors);

        validateOptionalNameLength("family", family, errors);

        validateSynonyms(synonyms, errors);
        validateSources(sources, errors);

    }

    /**
     * Adds an {@code INPUT_DATA_MISSING} error when a value is null or, for a
     * string, empty or whitespace-only. Other values, such as enums, are considered
     * missing only when they are null.
     *
     * @param field request field key attached to the error
     * @param value value to check
     * @param errors list to which a detected error is added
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

    /**
     * Adds a {@code NAME_TOO_LONG} error when a nonblank required name exceeds
     * the 40-character limit.
     *
     * @param field request field key attached to the error
     * @param name required name to check
     * @param errors list to which a detected error is added
     */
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
     * Checks an optional text value only when a nonblank value was supplied.
     * Null, empty, and whitespace-only values are allowed; other supplied values
     * may not exceed 40 characters. This helper currently checks the optional family.
     *
     * @param field request field key attached to the error
     * @param name optional text value to check
     * @param errors list to which a detected error is added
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

    /**
     * Requires an integer value and rejects values that are zero or negative.
     * A null value produces {@code INPUT_DATA_MISSING}; a value less than or equal
     * to zero produces {@code INVALID_NUMBER}.
     *
     * @param field request field key attached to the error
     * @param value integer value to check
     * @param errors list to which a detected error is added
     */
    private void validatePositiveNumber(
            String field,
            Integer value,
            List<ValidationError> errors
    ) {
        if (value == null) {
            errors.add(new ValidationError(field, UserCode.INPUT_DATA_MISSING));
            return;
        }

        if (value <= 0) {
            errors.add(new ValidationError(field, UserCode.INVALID_NUMBER));
        }
    }

    /**
     * Validates supplied synonym entries. A null or empty list is allowed. Every
     * entry in a nonempty list must be a nonnull object with a nonblank synonym name.
     * The list index is included in the field key so the UI can identify the entry.
     *
     * @param synonyms optional synonym entries
     * @param errors list to which detected errors are added
     */
    private void validateSynonyms(
            List<PlantSpeciesSynonyms> synonyms,
            List<ValidationError> errors
    ) {
        if (synonyms == null) {
            return; // No synonyms were supplied; the list is optional.
        }

        for (int i = 0; i < synonyms.size(); i++) {
            PlantSpeciesSynonyms synonym = synonyms.get(i);
            String field = "synonyms[" + i + "].name";

            if (synonym == null) {
                validateRequired(field, null, errors);
                continue;
            }

            validateRequired(field, synonym.getName(), errors);
        }
    }

    /**
     * Validates supplied source entries. A null or empty list is allowed. Every
     * entry in a nonempty list must be a nonnull object with a nonblank name and URL.
     * The list index is included in each field key so the UI can identify the entry.
     * This method checks that the URL is present, not whether its syntax is valid.
     *
     * @param sources optional source entries
     * @param errors list to which detected errors are added
     */
    private void validateSources(
            List<PlantSpeciesSource> sources,
            List<ValidationError> errors
    ) {
        if (sources == null) {
            return; // No sources were supplied; the list is optional.
        }

        for (int i = 0; i < sources.size(); i++) {
            PlantSpeciesSource source = sources.get(i);

            if (source == null) {
                validateRequired("sources[" + i + "]", null, errors);
                continue;
            }

            validateRequired("sources[" + i + "].name", source.getName(), errors);
            validateRequired("sources[" + i + "].url", source.getUrl(), errors);
        }
    }

    /**
     * Throws one exception containing all collected errors, or returns normally
     * when no errors were found.
     *
     * @param errors validation errors collected during the request checks
     * @throws ValidationException when the list contains one or more errors
     */
    private void throwIfInvalid(List<ValidationError> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
