package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.validation.PlantSpeciesValidatorService;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests application-level assessment using plant, species, and location lookups. */
class PlantAssesssmentServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);
    private static final Clock TEST_CLOCK = Clock.fixed(
            TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);


    @Test
    void assessesPlantUsingItsSpeciesAndLocation() {
        Plant plant = plant("species-1", "location-1");
        PlantSpecies species = species("species-1");
        Location location = location("location-1");
        PlantAssesssmentService service = service(plant, species, location);

        assertEquals(new AssessmentResult(Suitability.SUITABLE, AssessmentReason.LIGHT_LEVEL_MATCH),
                service.getLightAssessmentForPlant("plant-1"));
        assertEquals(new AssessmentResult(Suitability.PARTIALLY_SUITABLE,
                        AssessmentReason.TEMPERATURE_ONE_LEVEL_TOO_WARM),
                service.getTemperatureAssessmentForPlant("plant-1"));
        assertEquals(LightLevel.BRIGHT, service.getLightRequirementForPlant("plant-1"));
        assertEquals(TemperatureLevel.COOL, service.getTemperatureRequirementForPlant("plant-1"));
    }

    @Test
    void returnsNotAssessedWhenPlantLocationIsMissing() {
        Plant plant = plant("species-1", "missing-location");
        PlantAssesssmentService service = service(plant, species("species-1"), null);

        assertEquals(new AssessmentResult(Suitability.NOT_ASSESSED, AssessmentReason.PLANT_LOCATION_NOT_FOUND),
                service.getLightAssessmentForPlant("plant-1"));
    }

    @Test
    void returnsNotAssessedWhenPlantSpeciesIsMissing() {
        Plant plant = plant("missing-species", "location-1");
        PlantAssesssmentService service = service(plant, null, location("location-1"));

        assertEquals(new AssessmentResult(Suitability.NOT_ASSESSED, AssessmentReason.PLANT_SPECIES_NOT_FOUND),
                service.getTemperatureAssessmentForPlant("plant-1"));
    }

    @Test
    void throwsCodedExceptionWhenPlantDoesNotExist() {
        PlantAssesssmentService service = service(plant("species-1", "location-1"), species("species-1"),
                location("location-1"));

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> service.getLightAssessmentForPlant("missing-plant"));

        assertEquals(UserCode.PLANT_NOT_FOUND, exception.getErrorCodes().getFirst());
    }

    @Test
    void usesLocationLevelsForWateringState() {
        Plant plant = plant("species-1", "location-1");
        plant.setLastWateredDate(TODAY.minusDays(6));
        PlantAssesssmentService service = service(plant, species("species-1"), location("location-1"));

        var result = service.getPlantWateringStateForAllPlants();

        assertEquals(1, result.results().size());
        assertEquals(WateringStateReason.DUE_TODAY, result.results().getFirst().reason());
        assertEquals(TODAY, result.results().getFirst().nextWateringDate());
        assertEquals(List.of(), result.warnings());
    }

    @Test
    void returnsUnknownWateringStateAndWarningWhenSpeciesIsMissing() {
        PlantAssesssmentService service = service(plant("missing-species", "location-1"), null,
                location("location-1"));

        var result = service.getPlantWateringStateForAllPlants();

        assertEquals(1, result.results().size());
        assertEquals(WateringStateReason.UNKNOWN, result.results().getFirst().reason());
        assertEquals(1, result.warnings().size());
        assertEquals(UserCode.WATERING_STATE_SPECIES_NOT_FOUND,
                result.warnings().getFirst().code());
    }

    @Test
    void returnsUnknownWateringStateAndWarningWhenLocationIsMissing() {
        PlantAssesssmentService service = service(
                plant("species-1", "missing-location"), species("species-1"), null);

        var result = service.getPlantWateringStateForAllPlants();

        assertEquals(WateringStateReason.UNKNOWN, result.results().getFirst().reason());
        assertNull(result.results().getFirst().nextWateringDate());
        assertEquals(UserCode.WATERING_STATE_LOCATION_NOT_FOUND,
                result.warnings().getFirst().code());
    }
    @Test
    void requirementsThrowWhenPlantSpeciesIsMissing() {
        PlantAssesssmentService service = service(plant("missing-species", "location-1"),
                null, location("location-1"));

        NotFoundException lightError = assertThrows(NotFoundException.class,
                () -> service.getLightRequirementForPlant("plant-1"));
        NotFoundException temperatureError = assertThrows(NotFoundException.class,
                () -> service.getTemperatureRequirementForPlant("plant-1"));

        assertEquals(UserCode.PLANT_SPECIES_NOT_FOUND, lightError.getErrorCodes().getFirst());
        assertEquals(UserCode.PLANT_SPECIES_NOT_FOUND, temperatureError.getErrorCodes().getFirst());
    }

    @Test
    void returnsNotAssessedForTemperatureWhenLocationIsMissing() {
        PlantAssesssmentService service = service(plant("species-1", "missing-location"),
                species("species-1"), null);

        assertEquals(new AssessmentResult(Suitability.NOT_ASSESSED,
                        AssessmentReason.PLANT_LOCATION_NOT_FOUND),
                service.getTemperatureAssessmentForPlant("plant-1"));
    }

    @Test
    void returnsNotAssessedForLightWhenSpeciesIsMissing() {
        PlantAssesssmentService service = service(plant("missing-species", "location-1"),
                null, location("location-1"));

        assertEquals(new AssessmentResult(Suitability.NOT_ASSESSED,
                        AssessmentReason.PLANT_SPECIES_NOT_FOUND),
                service.getLightAssessmentForPlant("plant-1"));
    }
    private PlantAssesssmentService service(Plant plant, PlantSpecies species, Location location) {
        PlantRepository plants = new PlantRepository() {
            @Override public LoadResult<Plant> load() { return new LoadResult<>(List.of(), List.of()); }
            @Override public List<Plant> findAllPlants() { return List.of(plant); }
            @Override public Optional<Plant> findPlantById(String id) {
                return "plant-1".equals(id) ? Optional.of(plant) : Optional.empty();
            }
            @Override public Plant addPlant(Plant item) { return item; }
            @Override public Plant updatePlant(Plant item, PlantUpdateDeleteInput input) {
                return item;
            }
            @Override public void deletePlant(String plantId) { }
            @Override public Plant updatePlantWateringDate(
                    Plant item, PlantWateringConfirmationInput input) {
                return item;
            }
        };
        LocationRepository locations = new LocationRepository() {
            @Override public LoadResult<Location> load() { return new LoadResult<>(List.of(), List.of()); }
            @Override public List<Location> findAllLocations() {
                return location == null ? List.of() : List.of(location);
            }
            @Override public Optional<Location> findLocationById(String id) {
                return location != null && location.getId().equals(id)
                        ? Optional.of(location) : Optional.empty();
            }
            @Override public Location addLocation(Location item) { return item; }
            @Override public Location updateLocation(Location item, LocationUpdateDeleteInput input) {
                return item;
            }
            @Override public void deleteLocation(String id) { }
        };
        PlantSpeciesDefaultRepository defaults = new PlantSpeciesDefaultRepository() {
            @Override public List<PlantSpecies> findAllSpecies() {
                return species == null ? List.of() : List.of(species);
            }
            @Override public Optional<PlantSpecies> findSpeciesById(String id) {
                return species != null && species.getSpeciesId().equals(id)
                        ? Optional.of(species) : Optional.empty();
            }
            @Override public List<ApplicationWarning> getWarnings() { return List.of(); }
        };
        PlantSpeciesRepository activeSpecies = new PlantSpeciesRepository() {
            @Override public List<PlantSpecies> findAllSpecies() {
                return species == null ? List.of() : List.of(species);
            }
            @Override public Optional<PlantSpecies> findSpeciesById(String id) {
                return species != null && species.getSpeciesId().equals(id)
                        ? Optional.of(species) : Optional.empty();
            }
            @Override public List<ApplicationWarning> getWarnings() { return List.of(); }
            @Override public List<ApplicationWarning> addPlantSpecies(PlantSpecies item) { return List.of(); }
            @Override public List<ApplicationWarning> updatePlantSpecies(PlantSpecies item) { return List.of(); }
            @Override public List<ApplicationWarning> deletePlantSpecies(PlantSpecies item) { return List.of(); }
            @Override public void replaceAllSpecies(List<PlantSpecies> replacement) { }
        };
        return new PlantAssesssmentService(
                new PlantSpeciesService(defaults, activeSpecies,
                mock(PlantRepository.class), new PlantSpeciesValidatorService()), locations, plants, TEST_CLOCK);
    }

    private static Plant plant(String speciesId, String locationId) {
        Plant plant = new Plant();
        plant.setId("plant-1");
        plant.setPlantSpeciesId(speciesId);
        plant.setLocationId(locationId);
        plant.setLastWateredDate(TODAY.minusDays(7));
        return plant;
    }

    private static PlantSpecies species(String id) {
        PlantSpecies species = new PlantSpecies();
        species.setSpeciesId(id);
        species.setLightLevel(LightLevel.BRIGHT);
        species.setTemperatureLevel(TemperatureLevel.COOL);
        species.setBaseIntervalDays(7);
        return species;
    }

    private static Location location(String id) {
        Location location = new Location();
        location.setId(id);
        location.setLightLevel(LightLevel.BRIGHT);
        location.setTemperatureLevel(TemperatureLevel.NORMAL);
        return location;
    }
}

