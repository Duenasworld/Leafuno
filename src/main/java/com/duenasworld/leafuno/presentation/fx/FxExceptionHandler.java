package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.LeafunoException;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import com.duenasworld.leafuno.domain.errorHandling.SystemException;
import javafx.scene.control.Alert;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Translates exceptions from the application layer into messages for JavaFX users.
 *
 * <p>The controller calls this class at the UI boundary after a service call fails.
 * Application and domain code therefore do not need to know how JavaFX displays
 * errors or which language the user selected. This class resolves stable
 * {@code UserCode} values through {@link DisplayTexts}, which reads the active
 * {@code messages*.properties} bundle.</p>
 *
 * <p>Expected application failures have user-facing codes. Validation failures
 * additionally carry field names, so every invalid field can be shown in the
 * same alert. Unexpected exceptions do not expose their technical message or
 * stack trace in the UI; those details are written to the application log and
 * the user sees a generic localized message.</p>
 *
 * <p>This handler only presents the failure. It does not retry the operation,
 * modify application state, or decide whether a dialog should close. The caller
 * decides what to do after {@link #show(Throwable)} returns.</p>
 */
public final class FxExceptionHandler {

    /** Maps field names from the backend to the labels of the JavaFX forms. */
    private static final Map<String, String> FIELD_LABELS = Map.of(
            "locationName", "ui.location.label.name",
            "spotName", "ui.location.label.spot",
            "lightLevel", "ui.location.label.lightLevel",
            "temperatureLevel", "ui.location.label.temperatureLevel",
            "personalName", "ui.plant.label.name",
            "plantSpeciesId", "ui.plant.label.species",
            "locationId", "ui.plant.label.location",
            "lastWateredDate", "ui.plant.label.lastWatered"
    );

    /** Prevents creating instances of this utility class; all behavior is static. */
    private FxExceptionHandler() { }

    /**
     * Shows one error alert for a failed application operation.
     *
     * <ol>
     *   <li>For a {@link ValidationException}, translates each field error and
     *       combines them into one alert.</li>
     *   <li>For another {@link LeafunoException}, translates its error codes.
     *       Related item names from a {@link ConflictException} are appended so
     *       the user can understand what caused the conflict.</li>
     *   <li>For storage or system exceptions with a cause, logs the technical
     *       details for diagnosis. The cause is not shown in the alert.</li>
     *   <li>For an exception that is not a coded Leafuno exception, logs it and
     *       shows the generic localized unexpected-error text.</li>
     * </ol>
     *
     * <p>The method catches no exception itself: it expects the controller to
     * pass the exception it caught from a service call. Returning from this
     * method does not close the current window.</p>
     *
     * @param failure exception thrown by the failed service operation
     */
    public static void show(Throwable failure) {
        String message;

        // The exception type determines which additional information is available.
        // Check ValidationException first because it is also a LeafunoException.
        if (failure instanceof ValidationException validation) {
            // Validation returns one error per invalid field.
            // Translate each code and join the resulting texts with line breaks.
            message = validationMessage(validation);
        } else if (failure instanceof LeafunoException coded) {
            // Other known LeafunoExceptions contain one or more error codes.
            // The codes are language-neutral; DisplayTexts resolves them for the active locale.
            message = coded.getErrorCodes().stream()
                    .map(code -> DisplayTexts.text("userCode", code))
                    .collect(Collectors.joining("\n"));
            // A conflict may also identify related items, for example plants
            // that are still assigned to a location.
            if (failure instanceof ConflictException conflict && !conflict.getRelatedItems().isEmpty()) {
                message += "\n" + String.join(", ", conflict.getRelatedItems());
            }

            // Causes of storage and system failures are useful for diagnostics.
            // Log them, but do not expose them in the user-facing alert.
            if ((failure instanceof StorageException || failure instanceof SystemException)
                    && failure.getCause() != null) {
                System.getLogger(FxExceptionHandler.class.getName())
                        .log(System.Logger.Level.ERROR, "Technical Leafuno operation failed: ", failure);
            }
        } else {
            // Unknown failures have no safe, translatable Leafuno code.
            // Log the technical details and show only a generic localized message.
            System.getLogger(FxExceptionHandler.class.getName())
                    .log(System.Logger.Level.ERROR, "Unexpected application error: ", failure);
            message = DisplayTexts.text("error.unexpected");
        }

        // showAndWait opens a modal alert and returns after the user closes it.
        // It does not close the calling form or dialog; that remains the caller's decision.
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    /**
     * Creates one line per invalid field, for example "Standortname: ...".
     * Fields that do not appear in a form are shown without their technical name.
     *
     * @param validation validation failure from the application layer
     * @return localized message for the alert
     */
    static String validationMessage(ValidationException validation) {
        return validation.getValidationErrors().stream()
                .map(error -> {
                    String labelKey = FIELD_LABELS.get(error.field());
                    String text = DisplayTexts.text("userCode", error.code());

                    return labelKey == null
                            ? text
                            : DisplayTexts.text(labelKey) + ": " + text;
                })
                .distinct()
                .collect(Collectors.joining("\n"));
    }
}
