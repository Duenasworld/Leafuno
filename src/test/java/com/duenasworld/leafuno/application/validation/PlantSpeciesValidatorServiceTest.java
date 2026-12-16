package com.duenasworld.leafuno.application.validation;

import com.duenasworld.leafuno.application.dto.PlantSpeciesCreateInput;
import com.duenasworld.leafuno.application.dto.PlantSpeciesUpdateDeleteInput;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.ValidationError;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.PlantSpeciesSource;
import com.duenasworld.leafuno.domain.model.PlantSpeciesSynonyms;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlantSpeciesValidatorServiceTest {

    private final PlantSpeciesValidatorService validator = new PlantSpeciesValidatorService();

    @Test
    void acceptsValidSpeciesWithOmittedOptionalListsAndFamily() {
        assertDoesNotThrow(() -> validator.validateCreatePlantSpecies(createInput(
                "Bogenhanf", "Dracaena trifasciata", null, null,
                14, null)));
        assertDoesNotThrow(() -> validator.validateCreatePlantSpecies(createInput(
                "Bogenhanf", "Dracaena trifasciata", List.of(), "", 14, List.of())));
    }

    @Test
    void acceptsPopulatedOptionalSynonymsAndSources() {
        PlantSpeciesSynonyms synonym = new PlantSpeciesSynonyms();
        synonym.setName("Sansevieria trifasciata");
        PlantSpeciesSource source = new PlantSpeciesSource();
        source.setName("Botanical reference");
        source.setUrl("https://example.org/species");

        assertDoesNotThrow(() -> validator.validateCreatePlantSpecies(createInput(
                "Bogenhanf", "Dracaena trifasciata", List.of(synonym), "Asparagaceae",
                14, List.of(source))));
    }
    @Test
    void reportsRequiredValuesAndNonPositiveInterval() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateCreatePlantSpecies(new PlantSpeciesCreateInput(
                        " ", null, null, null, null, null, null,
                        0, null, null, null, null, null, null, "", null)));

        assertContains(exception, "name", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "botanicalName", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "userName", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "lightLevel", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "baseIntervalDays", UserCode.INVALID_NUMBER);
        assertTrue(exception.getValidationErrors().stream()
                .noneMatch(error -> error.field().equals("synonyms")));
    }

    @Test
    void reportsLongNamesAndOptionalFamily() {
        String tooLong = "x".repeat(41);
        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateCreatePlantSpecies(createInput(
                        tooLong, tooLong, null, tooLong, 1, null)));

        assertContains(exception, "name", UserCode.NAME_TOO_LONG);
        assertContains(exception, "botanicalName", UserCode.NAME_TOO_LONG);
        assertContains(exception, "family", UserCode.NAME_TOO_LONG);
    }

    @Test
    void reportsMissingFieldsInsideSuppliedSynonymsAndSources() {
        PlantSpeciesSynonyms blankSynonym = new PlantSpeciesSynonyms();
        blankSynonym.setName("  ");
        PlantSpeciesSource incompleteSource = new PlantSpeciesSource();
        incompleteSource.setName("");

        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateCreatePlantSpecies(createInput(
                        "Bogenhanf", "Dracaena trifasciata",
                        java.util.Arrays.asList(null, blankSynonym), null, 14,
                        java.util.Arrays.asList(null, incompleteSource))));

        assertContains(exception, "synonyms[0].name", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "synonyms[1].name", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "sources[0]", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "sources[1].name", UserCode.INPUT_DATA_MISSING);
        assertContains(exception, "sources[1].url", UserCode.INPUT_DATA_MISSING);
    }

    @Test
    void acceptsValidUpdateAndDeleteRequests() {
        PlantSpeciesUpdateDeleteInput valid = new PlantSpeciesUpdateDeleteInput(
                "species-1", "Bogenhanf", "Dracaena trifasciata", null, null,
                LightLevel.BRIGHT, TemperatureLevel.NORMAL, null, 14,
                null, null, null, null, null, null, "Patricia", null);

        assertDoesNotThrow(() -> validator.validateUpdatePlantSpecies(valid));
        assertDoesNotThrow(() -> validator.validateDeletePlantSpecies(valid));
    }
    @Test
    void requiresAnIdForUpdatesAndAnIdAndUserForDeletes() {
        ValidationException updateException = assertThrows(ValidationException.class,
                () -> validator.validateUpdatePlantSpecies(updateInput(null, "Bogenhanf", 14)));
        assertContains(updateException, "plantSpeciesId", UserCode.INPUT_DATA_MISSING);

        PlantSpeciesUpdateDeleteInput deleteInput = updateInput(null, "", 14);
        ValidationException deleteException = assertThrows(ValidationException.class,
                () -> validator.validateDeletePlantSpecies(deleteInput));
        assertContains(deleteException, "plantSpeciesId", UserCode.INPUT_DATA_MISSING);
        assertContains(deleteException, "updatedBy", UserCode.INPUT_DATA_MISSING);
    }

    private PlantSpeciesCreateInput createInput(
            String name,
            String botanicalName,
            List<PlantSpeciesSynonyms> synonyms,
            String family,
            Integer interval,
            List<PlantSpeciesSource> sources
    ) {
        return new PlantSpeciesCreateInput(name, botanicalName, synonyms, family,
                LightLevel.BRIGHT, TemperatureLevel.NORMAL, null, interval,
                null, null, null, null, null, null, "Patricia", sources);
    }

    private PlantSpeciesUpdateDeleteInput updateInput(String id, String name, Integer interval) {
        return new PlantSpeciesUpdateDeleteInput(id, name, "Dracaena trifasciata", null,
                null, LightLevel.BRIGHT, TemperatureLevel.NORMAL, null, interval,
                null, null, null, null, null, null, "", null);
    }

    private void assertContains(ValidationException exception, String field, UserCode code) {
        assertTrue(exception.getValidationErrors().contains(new ValidationError(field, code)),
                () -> "Expected " + code + " for " + field + " but got "
                        + exception.getValidationErrors());
    }
}


