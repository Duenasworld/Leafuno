package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 * Validates location input before the application creates or updates a location.
 */
@Service
public class LocationValidatorService {

    /**
     * Validates input for plant creation. A missing last-watered date is allowed because
     * Plant.createNew supplies the creation date as its default. The creating user is
     * required as audit context so the application can trace who created the plant; this
     * is a project rule beyond the plant-field requirements listed in the TechSpec.
     */
    public List<UserMessage> validateCreateLocation(LocationCreateInput input) {
        return validateLocationValues(
                input.roomName(),
                input.spotName(),
                input.createdBy(),
                OccuredAt.LOCATION_CREATE_PROCESS
        );
    }

    /**
     * Applies the same plant-field rules as creation to the proposed replacement values.
     * The updating user is required as audit context so changes can be traced. The service
     * checks that the plant itself exists before calling this method.
     */
    public List<UserMessage> validateUpdateLocation(LocationUpdateDeleteInput input) {
        return validateLocationValues(
                input.roomName(),
                input.spotName(),
                input.updatedBy(),
                OccuredAt.LOCATION_UPDATE_PROCESS
        );
    }

    /**
     * Runs each independent validation and collects all errors instead of stopping at the
     * first one. Each helper returns an Optional message: present means that check found
     * an error; empty means only that the individual check found no error. In particular,
     * blank IDs are reported by validateRequiredFields and skipped by the existence checks.
     */
    private List<UserMessage> validateLocationValues(
            String roomName,
            String spotName,
            String user,
            OccuredAt occuredAt
    ) {
        List<UserMessage> errors = new ArrayList<>();

        validateRequiredFields(roomName, spotName, user, occuredAt)
                .ifPresent(errors::add);
        validateNameLength(roomName, user, occuredAt).ifPresent(errors::add);
        validateNameLength(spotName, user, occuredAt).ifPresent(errors::add);

        return errors;
    }

    /**
     * Checks the required plant name, species ID, and location ID together. A missing
     * value produces one INPUT_DATA_MISSING message listing the missing fields. The date
     * is intentionally not required. The user is checked as required audit context by project
     * policy, in addition to the plant-field requirements in the TechSpec.
     */
    private Optional<UserMessage> validateRequiredFields(
            String roomName,
            String spotName,
            String user,
            OccuredAt occuredAt
    ) {
        List<String> missingFields = new ArrayList<>();
        if (isBlank(roomName)) missingFields.add("roomName");
        if (isBlank(spotName)) missingFields.add("spotName");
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
     * Rejects a nonblank plant name longer than the 40-character limit in the specification.
     * Blank names are reported by validateRequiredFields instead.
     */
    private Optional<UserMessage> validateNameLength(
            String name,
            String user,
            OccuredAt occuredAt
    ) {
        if (isBlank(name) || name.length() <= 40) {
            return Optional.empty();
        }

        return Optional.of(message(
                UserCode.NAME_TOO_LONG,
                occuredAt,
                user,
                "Name: " + name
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
