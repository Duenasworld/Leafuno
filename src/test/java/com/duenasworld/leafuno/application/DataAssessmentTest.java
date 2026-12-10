package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.SystemException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests application-level assessment using plant, species, and location lookups. */
class DataAssessmentTest {

    @Test
    void assessesPlantUsingItsSpeciesAndLocation() {
        Plant plant = plant("species-1", "location-1");
        PlantSpecies species = species("species-1");
        Location location = location("location-1");
        DataAssessment service = service(plant, species, location);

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
        DataAssessment service = service(plant, species("species-1"), null);

        assertEquals(new AssessmentResult(Suitability.NOT_ASSESSED, AssessmentReason.PLANT_LOCATION_NOT_FOUND),
                service.getLightAssessmentForPlant("plant-1"));
    }

    @Test
    void returnsNotAssessedWhenPlantSpeciesIsMissing() {
        Plant plant = plant("missing-species", "location-1");
        DataAssessment service = service(plant, null, location("location-1"));

        assertEquals(new AssessmentResult(Suitability.NOT_ASSESSED, AssessmentReason.PLANT_SPECIES_NOT_FOUND),
                service.getTemperatureAssessmentForPlant("plant-1"));
    }

    @Test
    void throwsCodedExceptionWhenPlantDoesNotExist() {
        DataAssessment service = service(plant("species-1", "location-1"), species("species-1"),
                location("location-1"));

        SystemException exception = assertThrows(SystemException.class,
                () -> service.getLightAssessmentForPlant("missing-plant"));

        assertEquals(UserCode.PLANT_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    void returnsWateringStateForPlantWithKnownSpecies() {
        DataAssessment service = service(plant("species-1", "location-1"), species("species-1"),
                location("location-1"));

        var result = service.getPlantWateringStateForAllPlants();

        assertEquals(1, result.results().size());
        assertEquals(WateringStateReason.DUE_TODAY, result.results().getFirst().reason());
        assertEquals(LocalDate.now(), result.results().getFirst().nextWateringDate());
        assertEquals(List.of(), result.userMessages());
    }

    @Test
    void returnsUnknownWateringStateAndWarningWhenSpeciesIsMissing() {
        DataAssessment service = service(plant("missing-species", "location-1"), null,
                location("location-1"));

        var result = service.getPlantWateringStateForAllPlants();

        assertEquals(1, result.results().size());
        assertEquals(WateringStateReason.UNKNOWN, result.results().getFirst().reason());
        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.WATERING_STATE_SPECIES_NOT_FOUND,
                result.userMessages().getFirst().getErrorCode());
    }

    private DataAssessment service(Plant plant, PlantSpecies species, Location location) {
        PlantRepository plants = new PlantRepository() {
            @Override public List<UserMessage> load() { return List.of(); }
            @Override public List<Plant> findAllPlants() { return List.of(plant); }
            @Override public Optional<Plant> findPlantById(String id) {
                return "plant-1".equals(id) ? Optional.of(plant) : Optional.empty();
            }
            @Override public List<UserMessage> addPlant(Plant item) { return List.of(); }
            @Override public CRUDResult<Plant> updatePlant(Plant item, PlantUpdateDeleteInput input) {
                return new CRUDResult<>(item, List.of());
            }
            @Override public CRUDResult<Plant> deletePlant(Plant item, String modifiedBy) {
                return new CRUDResult<>(null, List.of());
            }
            @Override public CRUDResult<Plant> updatePlantWateringDate(
                    Plant item, PlantWateringConfirmationInput input) {
                return new CRUDResult<>(item, List.of());
            }
        };
        LocationRepository locations = new LocationRepository() {
            @Override public List<UserMessage> load() { return List.of(); }
            @Override public List<Location> findAllLocations() {
                return location == null ? List.of() : List.of(location);
            }
            @Override public Optional<Location> findLocationById(String id) {
                return location != null && location.getId().equals(id)
                        ? Optional.of(location) : Optional.empty();
            }
            @Override public List<UserMessage> addLocation(Location item) { return List.of(); }
            @Override public CRUDResult<Location> updateLocation(Location item, LocationUpdateDeleteInput input) {
                return new CRUDResult<>(item, List.of());
            }
            @Override public CRUDResult<Location> deleteLocation(Location item, String modifiedBy) {
                return new CRUDResult<>(null, List.of());
            }
        };
        PlantSpeciesRepository defaults = new PlantSpeciesRepository() {
            @Override public List<PlantSpecies> findAllSpecies() {
                return species == null ? List.of() : List.of(species);
            }
            @Override public Optional<PlantSpecies> findSpeciesById(String id) {
                return species != null && species.getId().equals(id)
                        ? Optional.of(species) : Optional.empty();
            }
            @Override public List<UserMessage> getMessages() { return List.of(); }
        };
        PlantSpeciesUserRepository userSpecies = new PlantSpeciesUserRepository() {
            @Override public List<PlantSpecies> findAllSpecies() { return List.of(); }
            @Override public Optional<PlantSpecies> findSpeciesById(String id) { return Optional.empty(); }
            @Override public List<UserMessage> getMessages() { return List.of(); }
            @Override public List<UserMessage> addPlantSpecies(PlantSpecies item) { return List.of(); }
            @Override public List<UserMessage> updatePlantSpecies(PlantSpecies item) { return List.of(); }
            @Override public List<UserMessage> deletePlantSpecies(PlantSpecies item) { return List.of(); }
        };
        return new DataAssessment(new PlantSpeciesService(defaults, userSpecies), locations, plants);
    }

    private static Plant plant(String speciesId, String locationId) {
        Plant plant = new Plant();
        plant.setId("plant-1");
        plant.setPlantSpeciesId(speciesId);
        plant.setLocationId(locationId);
        plant.setLastWateredDate(LocalDate.now().minusDays(7));
        return plant;
    }

    private static PlantSpecies species(String id) {
        PlantSpecies species = new PlantSpecies();
        species.setId(id);
        species.setLightRequirement(LightLevel.BRIGHT);
        species.setTemperatureRequirement(TemperatureLevel.COOL);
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
