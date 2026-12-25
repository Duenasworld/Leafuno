package com.duenasworld.leafuno.infrastructure.web;

import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import com.duenasworld.leafuno.domain.errorHandling.SystemException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.ValidationError;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.List;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void mapsValidationErrorsToBadRequestWithFieldDetails() {
        ValidationException exception = new ValidationException(List.of(
                new ValidationError("locationName", UserCode.INPUT_DATA_MISSING),
                new ValidationError("spotName", UserCode.NAME_TOO_LONG)));

        var response = handler.handleLeafunoException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ProblemDetail body = response.getBody();
        assertEquals(List.of("INPUT_DATA_MISSING", "NAME_TOO_LONG"), body.getProperties().get("errorCodes"));
        assertEquals(2, ((List<?>) body.getProperties().get("fieldErrors")).size());
    }

    @Test
    void mapsNotFoundTo404() {
        var response = handler.handleLeafunoException(new NotFoundException(UserCode.LOCATION_NOT_FOUND));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void mapsConflictTo409AndIncludesRelatedItemsWhenPresent() {
        var response = handler.handleLeafunoException(new ConflictException(
                UserCode.LOCATION_HAS_STILL_PLANTS, List.of("Moni", "Pilea")));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(List.of("Moni", "Pilea"), response.getBody().getProperties().get("relatedItems"));
    }

    @Test
    void omitsRelatedItemsWhenConflictHasNoDetails() {
        var response = handler.handleLeafunoException(new ConflictException(UserCode.PLANT_NAME_ALREADY_USED));
        assertFalse(response.getBody().getProperties().containsKey("relatedItems"));
    }

    @Test
    void mapsStorageAndSystemErrorsToInternalServerError() {
        var storage = withoutExpectedErrorLog(() -> handler.handleLeafunoException(new StorageException(
                UserCode.FILE_SAVE_ERROR, new IllegalStateException("technical cause"))));
        var system = handler.handleLeafunoException(new SystemException(UserCode.FILE_LOAD_ERROR));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, storage.getStatusCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, system.getStatusCode());
        assertTrue(storage.getBody().getDetail().contains("could not be completed"));
    }

    @Test
    void mapsMissingStaticResourcesTo404() {
        assertEquals(HttpStatus.NOT_FOUND, handler.handleMissingResource().getStatusCode());
    }

    @Test
    void preservesExplicitHttpStatus() {
        var response = handler.handleResponseStatus(
                new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void hidesUnexpectedExceptionDetails() {
        var response = withoutExpectedErrorLog(() -> handler.handleUnexpected(
                new IllegalStateException("secret internal detail")));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred.", response.getBody().getDetail());
        assertFalse(response.getBody().getDetail().contains("secret internal detail"));
    }

    // These tests deliberately trigger errors. Restore the logger immediately afterwards.
    private <T> T withoutExpectedErrorLog(Supplier<T> action) {
        Logger logger = Logger.getLogger(ApiExceptionHandler.class.getName());
        Level previous = logger.getLevel();
        try {
            logger.setLevel(Level.OFF);
            return action.get();
        } finally {
            logger.setLevel(previous);
        }
    }
}
