package com.duenasworld.leafuno.application.validation;

import static org.apache.logging.log4j.util.Strings.isBlank;

import com.duenasworld.leafuno.application.LocationRepository;
import com.duenasworld.leafuno.application.PlantSpeciesService;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.*;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Collects field-level validation errors for plant create, update, delete, and watering requests.
 *
 * <p>This service checks request values and contains lookup checks for referenced
 * species and locations. It does not create or persist plants; {@code PlantService}
 * coordinates those use cases. All errors found in one validation call are placed
 * in a {@link ValidationException}.</p>
 *
 * <p>A full plant update requires a watering date. Create requests and watering
 * confirmations allow an omitted date under their separate rules.</p>
 */
@Service
public class PlantValidatorService {
    private final PlantSpeciesService catalog;
    private final LocationRepository locationRepository;
    private final Clock clock;

    private static final int MAX_NAME_LENGTH = 40;

    /**
     * Creates the validator with access to the species catalogue, location inventory,
     * and a clock for checking dates against today.
     *
     * @param catalog            source used to look up plant species IDs
     * @param locationRepository source used to look up location IDs
     * @param clock              clock used to determine the current date consistently
     */
    public PlantValidatorService(
            PlantSpeciesService catalog,
            LocationRepository locationRepository,
            Clock clock
    ) {
        this.catalog = catalog;
        this.locationRepository = locationRepository;
        this.clock = clock;

    }

    /**
     * Validates a create request before a plant is constructed.
     *
     * <p>The personal name, species ID, location ID, and creating user are required.
     * The name may contain at most 40 characters. A missing last-watered date is
     * accepted here because {@code Plant.createNew} supplies its default. A supplied
     * date later than today is rejected. The creating user is required as project audit
     * context.</p>
     *
     * @param input plant creation values
     * @throws ValidationException when one or more input values are invalid
     */
    public void validateCreatePlant(PlantCreateInput input) {
        List<ValidationError> errors = new ArrayList<>();

        validateOptionalWateringDate("lastWateredDate", input.lastWateredDate(), errors);
        validatePlantValues(
                input.personalName(),
                input.plantSpeciesId(),
                input.locationId(),
                input.createdBy(),
                "createdBy",
                errors
        );

        throwIfInvalid(errors);
    }

    /**
     * Validates a full plant update request.
     *
     * <p>The ID, personal name, species ID, location ID, updating user, and watering
     * date are required by the current implementation. The name is limited to 40
     * characters, and future watering dates are rejected. This method checks that an
     * ID is present; {@code PlantService} checks whether the plant exists after this
     * validation completes.</p>
     *
     * @param input plant ID and proposed replacement values
     * @throws ValidationException when one or more input values are invalid
     */
    public void validateUpdatePlant(PlantUpdateDeleteInput input) {
        List<ValidationError> errors = new ArrayList<>();

        validateRequired("plantId", input.plantId(), errors);
        validateWateringDate("lastWateredDate", input.lastWateredDate(), errors);

        validatePlantValues(
                input.personalName(),
                input.plantSpeciesId(),
                input.locationId(),
                input.updatedBy(),
                "modifiedBy",
                errors
        );

        throwIfInvalid(errors);
    }

    /**
     * Validates the request fields needed to delete a plant.
     *
     * <p>The plant ID and updating user must be nonblank. This method does not check
     * whether the plant exists; {@code PlantService} performs that lookup.</p>
     *
     * @param input plant ID and audit information
     * @throws ValidationException when one or more input values are invalid
     */
    public void validateDeletePlant(PlantUpdateDeleteInput input) {
        List<ValidationError> errors = new ArrayList<>();

        validateRequired("plantId", input.plantId(), errors);
        validateRequired("updatedBy", input.updatedBy(), errors);

        throwIfInvalid(errors);
    }

    /**
     * Validates a watering-confirmation request.
     *
     * <p>The plant ID and updating user are required. The selected date is optional,
     * but if supplied it must not be later than today.</p>
     *
     * @param input plant ID, updating user, and optional actual watering date
     * @throws ValidationException when one or more input values are invalid
     */
    public void validatePlantWateringDate(PlantWateringConfirmationInput input) {
        List<ValidationError> errors = new ArrayList<>();

        validateRequired("plantId", input.plantId(), errors);
        validateOptionalWateringDate("lastWateringDate", input.lastWateringDate().orElse(null), errors);
        validateRequired("updatedBy", input.updatedBy(), errors);

        throwIfInvalid(errors);
    }

    /**
     * Checks required plant fields, name length, and whether the associated species
     * and location IDs can be resolved.
     *
     */
    private void validatePlantValues(
            String personalName,
            String plantSpeciesId,
            String locationId,
            String user,
            String userField,
            List<ValidationError> errors
    ) {
        validateRequired("personalName", personalName, errors);
        validateRequired("plantSpeciesId", plantSpeciesId, errors);
        validateRequired("locationId", locationId, errors);
        validateRequired(userField, user, errors);

        validateNameLength("personalName", personalName, errors);

        validateSpeciesExists("plantSpeciesId", plantSpeciesId, errors);
        validateLocationExists("locationId", locationId, errors);

    }

    /**
     * Adds {@code INPUT_DATA_MISSING} if a value is null or if a string is empty
     * or whitespace-only. Enums and dates are required only to be non-null.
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
     * Adds {@code NAME_TOO_LONG} when a nonblank plant name exceeds 40 characters.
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
     * Rejects a missing or future last-watered date. This helper is currently used
     * for full updates, so {@code null} produces {@code LAST_WATERED_DATE_ERROR}.
     * This differs from creation and watering confirmation, where the date is optional.
     *
     * @param field  field key to attach to the validation error
     * @param date   proposed date
     * @param errors collected validation errors
     */
    private void validateWateringDate(
            String field,
            LocalDate date,
            List<ValidationError> errors
    ) {

        if ((date == null) || date.isAfter(LocalDate.now(clock))) {
            errors.add(new ValidationError(field, UserCode.LAST_WATERED_DATE_ERROR));
        }

    }

    /**
     * Rejects a future date but accepts {@code null}. Used where the request permits
     * no date, such as creation and watering confirmation.
     *
     * @param field  field key to attach to the validation error
     * @param date   optional proposed date
     * @param errors collected validation errors
     */
    private void validateOptionalWateringDate(
            String field,
            LocalDate date,
            List<ValidationError> errors
    ) {

        if ((date != null) && date.isAfter(LocalDate.now(clock))) {
            errors.add(new ValidationError(field, UserCode.LAST_WATERED_DATE_ERROR));
        }

    }


    /**
     * Adds {@code PLANT_SPECIES_NOT_FOUND} when a nonblank ID cannot be found in the
     * combined catalogue. Blank IDs are skipped because the required-field check
     * reports them as {@code INPUT_DATA_MISSING}.
     */
    private void validateSpeciesExists(
            String field,
            String plantSpeciesId,
            List<ValidationError> errors

    ) {
        if (!isBlank(plantSpeciesId) && catalog.findSpeciesById(plantSpeciesId).isEmpty()) {
            errors.add(new ValidationError(field, UserCode.PLANT_SPECIES_NOT_FOUND));
        }

    }

    /**
     * Adds {@code LOCATION_NOT_FOUND} when a nonblank ID is absent from the location
     * repository. Blank IDs are skipped because the required-field check reports
     * them as {@code INPUT_DATA_MISSING}.
     *
     * @param field      field key to attach to the validation error
     * @param locationId location ID to look up
     * @param errors     collected validation errors
     */
    private void validateLocationExists(
            String field,
            String locationId,
            List<ValidationError> errors

    ) {
        if (!isBlank(locationId) && locationRepository.findLocationById(locationId).isEmpty()) {
            errors.add(new ValidationError(field, UserCode.LOCATION_NOT_FOUND));
        }

    }

    /**
     * Throws one exception containing all collected errors; does nothing if the list is empty.
     */
    private void throwIfInvalid(List<ValidationError> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
