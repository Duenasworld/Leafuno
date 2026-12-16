package com.duenasworld.leafuno.application.validation;

import com.duenasworld.leafuno.application.PlantRepository;
import com.duenasworld.leafuno.application.LocationRepository;
import com.duenasworld.leafuno.application.PlantSpeciesDefaultRepository;
import com.duenasworld.leafuno.application.PlantSpeciesRepository;
import com.duenasworld.leafuno.application.PlantSpeciesService;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.ValidationError;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyString;

class PlantValidatorServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);
    private static final Clock CLOCK = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    private PlantSpeciesRepository speciesRepository;
    private LocationRepository locationRepository;
    private PlantValidatorService validator;

    @BeforeEach
    void setUp() {
        PlantSpeciesDefaultRepository defaults = mock(PlantSpeciesDefaultRepository.class);
        speciesRepository = mock(PlantSpeciesRepository.class);
        locationRepository = mock(LocationRepository.class);
        when(speciesRepository.findSpeciesById("species-1")).thenReturn(Optional.of(new PlantSpecies()));
        when(locationRepository.findLocationById("location-1")).thenReturn(Optional.of(new Location()));
        validator = new PlantValidatorService(
                new PlantSpeciesService(defaults, speciesRepository,
                mock(PlantRepository.class), new PlantSpeciesValidatorService()), locationRepository, CLOCK);
    }

    @Test
    void acceptsCreateWithAnOptionalMissingWateringDateAndBoundaryLengthName() {
        assertDoesNotThrow(() -> validator.validateCreatePlant(new PlantCreateInput(
                "x".repeat(40), "species-1", "location-1", null, null, "Patricia")));

        verify(speciesRepository).findSpeciesById("species-1");
        verify(locationRepository).findLocationById("location-1");
    }

    @Test
    void reportsMissingFieldsWithoutLookingUpBlankReferences() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateCreatePlant(new PlantCreateInput(
                        " ", " ", null, null, null, "")));

        assertContains(exception, "personalName", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "plantSpeciesId", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "locationId", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "createdBy", UserCode.INPUT_DATA_MISSING);
        verify(speciesRepository, never()).findSpeciesById(anyString());
        verify(locationRepository, never()).findLocationById(anyString());
    }

    @Test
    void reportsLongNameUnknownReferencesAndFutureWateringDateTogether() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateCreatePlant(new PlantCreateInput(
                        "x".repeat(41), "missing-species", "missing-location",
                        TODAY.plusDays(1), null, "Patricia")));

        assertContains(exception, "personalName", UserCode.NAME_TOO_LONG);
        assertContains(exception, "plantSpeciesId", UserCode.PLANT_SPECIES_NOT_FOUND);
        assertContains(exception, "locationId", UserCode.LOCATION_NOT_FOUND);
        assertContains(exception, "lastWateredDate", UserCode.LAST_WATERED_DATE_ERROR);
    }

    @Test
    void requiresWateringDateForFullUpdateButAllowsOmittingItForConfirmation() {
        PlantUpdateDeleteInput withoutUpdateDate = new PlantUpdateDeleteInput(
                "plant-1", "Moni", "species-1", "location-1", null, null, "Patricia");
        ValidationException updateException = assertThrows(ValidationException.class,
                () -> validator.validateUpdatePlant(withoutUpdateDate));
        assertContains(updateException, "lastWateredDate", UserCode.LAST_WATERED_DATE_ERROR);

        assertDoesNotThrow(() -> validator.validatePlantWateringDate(
                new PlantWateringConfirmationInput("plant-1", "Patricia", Optional.empty())));
        assertDoesNotThrow(() -> validator.validatePlantWateringDate(
                new PlantWateringConfirmationInput("plant-1", "Patricia", Optional.of(TODAY))));
    }

    @Test
    void rejectsFutureWateringDateForConfirmationAndMissingDeleteFields() {
        ValidationException wateringException = assertThrows(ValidationException.class,
                () -> validator.validatePlantWateringDate(new PlantWateringConfirmationInput(
                        "plant-1", "Patricia", Optional.of(TODAY.plusDays(1)))));
        assertContains(wateringException, "lastWateringDate", UserCode.LAST_WATERED_DATE_ERROR);

        PlantUpdateDeleteInput missingDeleteFields = new PlantUpdateDeleteInput(
                null, null, null, null, null, null, " ");
        ValidationException deleteException = assertThrows(ValidationException.class,
                () -> validator.validateDeletePlant(missingDeleteFields));
        assertContains(deleteException, "plantId", UserCode.INPUT_DATA_MISSING);
        assertContains(deleteException, "updatedBy", UserCode.INPUT_DATA_MISSING);
    }

    private void assertContains(ValidationException exception, String field, UserCode code) {
        assertTrue(exception.getValidationErrors().contains(new ValidationError(field, code)),
                () -> "Expected " + code + " for " + field + " but got " + exception.getValidationErrors());
    }
}
