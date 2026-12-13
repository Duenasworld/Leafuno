package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Validates plant input before the application creates or updates a plant.
 */
@Service
public class PlantValidatorService {
    private final PlantSpeciesService catalog;
    private final LocationRepository locationRepository;
    private final Clock clock;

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
     * Validates input for plant creation. A missing last-watered date is allowed because
     * Plant.createNew supplies the creation date as its default. The creating user is
     * required as audit context so the application can trace who created the plant; this
     * is a project rule beyond the plant-field requirements listed in the TechSpec.
     */
    public List<UserMessage> validateCreatePlant(PlantCreateInput input) {
        return validatePlantValues(
                input.personalName(),
                input.plantSpeciesId(),
                input.locationId(),
                input.lastWateredDate(),
                input.createdBy(),
                OccuredAt.PLANT_CREATE_PROCESS
        );
    }

    /**
     * Applies the same plant-field rules as creation to the proposed replacement values.
     * The updating user is required as audit context so changes can be traced. The service
     * checks that the plant itself exists before calling this method.
     */
    public List<UserMessage> validateUpdatePlant(PlantUpdateDeleteInput input) {
        return validatePlantValues(
                input.personalName(),
                input.plantSpeciesId(),
                input.locationId(),
                input.lastWateredDate(),
                input.updatedBy(),
                OccuredAt.PLANT_UPDATE_PROCESS
        );
    }

    /**
     * Runs each independent validation and collects all errors instead of stopping at the
     * first one. Each helper returns an Optional message: present means that check found
     * an error; empty means only that the individual check found no error. In particular,
     * blank IDs are reported by validateRequiredFields and skipped by the existence checks.
     */
    private List<UserMessage> validatePlantValues(
            String personalName,
            String plantSpeciesId,
            String locationId,
            LocalDate lastWateredDate,
            String user,
            OccuredAt occuredAt
    ) {
        List<UserMessage> errors = new ArrayList<>();

        validateRequiredFields(personalName, plantSpeciesId, locationId, user, occuredAt)
                .ifPresent(errors::add);
        validateSpeciesExists(plantSpeciesId, user, occuredAt).ifPresent(errors::add);
        validateLocationExists(locationId, user, occuredAt).ifPresent(errors::add);
        validateWateringDate(lastWateredDate, user, occuredAt).ifPresent(errors::add);
        validateNameLength(personalName, user, occuredAt).ifPresent(errors::add);

        return errors;
    }

    /**
     * Checks the required plant name, species ID, and location ID together. A missing
     * value produces one INPUT_DATA_MISSING message listing the missing fields. The date
     * is intentionally not required. The user is checked as required audit context by project
     * policy, in addition to the plant-field requirements in the TechSpec.
     */
    private Optional<UserMessage> validateRequiredFields(
            String personalName,
            String plantSpeciesId,
            String locationId,
            String user,
            OccuredAt occuredAt
    ) {
        List<String> missingFields = new ArrayList<>();
        if (isBlank(personalName)) missingFields.add("Name");
        if (isBlank(plantSpeciesId)) missingFields.add("Species ID");
        if (isBlank(locationId)) missingFields.add("Location ID");
        if (isBlank(user)) missingFields.add("User");

        if (missingFields.isEmpty()) return Optional.empty();

        return Optional.of(message(
                UserCode.INPUT_DATA_MISSING,
                occuredAt,
                user,
                "Missing required fields: " + String.join(", ", missingFields)
        ));
    }

    /**
     * Checks whether a nonblank species ID exists in the combined catalog. Blank IDs are
     * skipped because validateRequiredFields reports them; this avoids an additional,
     * misleading PLANT_SPECIES_NOT_FOUND message for the same missing input.
     */
    private Optional<UserMessage> validateSpeciesExists(
            String plantSpeciesId,
            String user,
            OccuredAt occuredAt
    ) {
        if (isBlank(plantSpeciesId) || catalog.findSpeciesById(plantSpeciesId).isPresent()) {
            return Optional.empty();
        }
        return Optional.of(message(
                UserCode.PLANT_SPECIES_NOT_FOUND,
                occuredAt,
                user,
                "Species ID: " + plantSpeciesId
        ));
    }

    /**
     * Checks whether a nonblank location ID exists in the location repository. Blank IDs
     * are handled by validateRequiredFields, so this check does not report them as unknown.
     */
    private Optional<UserMessage> validateLocationExists(
            String locationId,
            String user,
            OccuredAt occuredAt
    ) {
        if (isBlank(locationId) || locationRepository.findLocationById(locationId).isPresent()) {
            return Optional.empty();
        }
        return Optional.of(message(
                UserCode.PLANT_LOCATION_NOT_FOUND,
                occuredAt,
                user,
                "Location ID: " + locationId
        ));
    }

    /**
     * Rejects a supplied last-watered date that is later than today. Null is allowed: for
     * creation it is replaced with today by Plant.createNew; for updates, null follows the
     * current update-input behavior and is not rejected by this rule.
     */
    private Optional<UserMessage> validateWateringDate(
            LocalDate lastWateredDate,
            String user,
            OccuredAt occuredAt
    ) {
        if (lastWateredDate == null || !lastWateredDate.isAfter(LocalDate.now(clock))) {
            return Optional.empty();
        }
        return Optional.of(message(
                UserCode.LAST_WATERED_DATE_IN_FUTURE,
                occuredAt,
                user,
                "Last watered date: " + lastWateredDate
        ));
    }

    /**
     * Rejects a nonblank plant name longer than the 40-character limit in the specification.
     * Blank names are reported by validateRequiredFields instead.
     */
    private Optional<UserMessage> validateNameLength(
            String personalName,
            String user,
            OccuredAt occuredAt
    ) {
        if (isBlank(personalName) || personalName.length() <= 40) {
            return Optional.empty();
        }

        return Optional.of(message(
                UserCode.NAME_TOO_LONG,
                occuredAt,
                user,
                "Plant name: " + personalName
        ));
    }

    /**
     * Treats null, the empty string, and strings containing only whitespace as blank.
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * Creates a coded validation error with the operation context and user that submitted
     * the input. The presentation layer uses the code to choose the localized message.
     */
    private UserMessage message(
            UserCode code,
            OccuredAt occuredAt,
            String user,
            String details
    ) {
        return new UserMessage(UserMessage.Type.ERROR, code, occuredAt, user, details);
    }
}
