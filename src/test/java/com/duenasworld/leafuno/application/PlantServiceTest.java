package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.validation.PlantSpeciesValidatorService;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.application.validation.PlantValidatorService;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.ValidationError;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlantServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);
    private static final Clock TEST_CLOCK = Clock.fixed(
            TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    @Test
    void returnsAllPlantsFromRepository() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant expected = plant("plant-1", "Moni");
        repository.plants.add(expected);

        assertEquals(List.of(expected), service(repository).getAllPlants());
    }

    @Test
    void findsPlantById() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant expected = plant("plant-1", "Moni");
        repository.plants.add(expected);

        assertSame(expected, service(repository).findPlantById("plant-1").orElseThrow());
    }

    @Test
    void returnsEmptyForUnknownPlantId() {
        assertTrue(service(new FakePlantRepository()).findPlantById("unknown").isEmpty());
    }

    @Test
    void createsPlantAndReturnsItAfterSaving() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantCreateInput input = createInput("Moni", "monstera_deliciosa", "location-1",
                TODAY.minusDays(2));

        Plant created = service(repository).createPlant(input);

        assertEquals("Moni", created.getPersonalName());
        assertEquals("monstera_deliciosa", created.getPlantSpeciesId());
        assertEquals("location-1", created.getLocationId());
        assertEquals(TODAY.minusDays(2), created.getLastWateredDate());
        assertEquals(1, repository.addCalls);
        assertSame(created, repository.plants.getFirst());
    }

    @Test
    void defaultsMissingLastWateredDateToToday() {
        Plant created = service(new FakePlantRepository()).createPlant(
                createInput("Moni", "monstera_deliciosa", "location-1", null));

        assertEquals(TODAY, created.getLastWateredDate());
    }

    @Test
    void rejectsMissingPlantNameAndDoesNotSave() {
        FakePlantRepository repository = new FakePlantRepository();

        ValidationException exception = assertThrows(ValidationException.class,
                () -> service(repository).createPlant(
                        createInput(" ", "monstera_deliciosa", "location-1", null)));

        assertErrors(exception,
                new ValidationError("personalName", UserCode.INPUT_DATA_MISSING));
        assertEquals(0, repository.addCalls);
    }

    @Test
    void rejectsUnknownSpeciesAndDoesNotSave() {
        FakePlantRepository repository = new FakePlantRepository();

        ValidationException exception = assertThrows(ValidationException.class,
                () -> service(repository).createPlant(
                        createInput("Moni", "unknown-species", "location-1", null)));

        assertErrors(exception,
                new ValidationError("plantSpeciesId", UserCode.PLANT_SPECIES_NOT_FOUND));
        assertEquals(0, repository.addCalls);
    }

    @Test
    void rejectsUnknownLocationAndDoesNotSave() {
        FakePlantRepository repository = new FakePlantRepository();

        ValidationException exception = assertThrows(ValidationException.class,
                () -> service(repository).createPlant(
                        createInput("Moni", "monstera_deliciosa", "unknown-location", null)));

        assertErrors(exception,
                new ValidationError("locationId", UserCode.LOCATION_NOT_FOUND));
        assertEquals(0, repository.addCalls);
    }

    @Test
    void rejectsFutureLastWateredDateAndDoesNotSave() {
        FakePlantRepository repository = new FakePlantRepository();

        ValidationException exception = assertThrows(ValidationException.class,
                () -> service(repository).createPlant(
                        createInput("Moni", "monstera_deliciosa", "location-1", TODAY.plusDays(1))));

        assertErrors(exception,
                new ValidationError("lastWateredDate", UserCode.LAST_WATERED_DATE_ERROR));
        assertEquals(0, repository.addCalls);
    }

    @Test
    void rejectsPlantNameLongerThanFortyCharacters() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> service(new FakePlantRepository()).createPlant(
                        createInput("M".repeat(41), "monstera_deliciosa", "location-1", null)));

        assertErrors(exception,
                new ValidationError("personalName", UserCode.NAME_TOO_LONG));
    }

    @Test
    void acceptsPlantNameAtFortyCharacterLimit() {
        String name = "M".repeat(40);
        Plant created = service(new FakePlantRepository()).createPlant(
                createInput(name, "monstera_deliciosa", "location-1", null));

        assertEquals(name, created.getPersonalName());
    }

    @Test
    void updatesExistingPlant() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant existing = plant("plant-1", "Old name");
        repository.plants.add(existing);
        PlantUpdateDeleteInput input = updateInput(
                "plant-1", "New name", "pothos", "location-2", TODAY.minusDays(1));

        Plant updated = service(repository).updatePlant(input);

        assertSame(existing, updated);
        assertEquals("New name", updated.getPersonalName());
        assertEquals("pothos", updated.getPlantSpeciesId());
        assertEquals("location-2", updated.getLocationId());
        assertEquals(1, repository.updateCalls);
    }

    @Test
    void reportsUnknownPlantOnUpdate() {
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> service(new FakePlantRepository()).updatePlant(
                        updateInput("missing", "Moni", "monstera_deliciosa", "location-1", TODAY)));

        assertEquals(List.of(UserCode.PLANT_NOT_FOUND), exception.getErrorCodes());
    }

    @Test
    void collectsSeveralUpdateErrorsAndDoesNotUpdate() {
        FakePlantRepository repository = new FakePlantRepository();
        repository.plants.add(plant("plant-1", "Moni"));
        PlantUpdateDeleteInput input = updateInput(
                "plant-1", "M".repeat(41), "unknown-species", "unknown-location", TODAY.plusDays(1));

        ValidationException exception = assertThrows(ValidationException.class,
                () -> service(repository).updatePlant(input));

        assertErrors(exception,
                new ValidationError("lastWateredDate", UserCode.LAST_WATERED_DATE_ERROR),
                new ValidationError("personalName", UserCode.NAME_TOO_LONG),
                new ValidationError("plantSpeciesId", UserCode.PLANT_SPECIES_NOT_FOUND),
                new ValidationError("locationId", UserCode.LOCATION_NOT_FOUND));
        assertEquals(0, repository.updateCalls);
    }

    @Test
    void requiresPlantIdBeforeDeleting() {
        FakePlantRepository repository = new FakePlantRepository();

        ValidationException exception = assertThrows(ValidationException.class,
                () -> service(repository).deletePlant(
                        updateInput(" ", "Moni", "monstera_deliciosa", "location-1", TODAY)));

        assertErrors(exception, new ValidationError("plantId", UserCode.INPUT_DATA_MISSING));
        assertEquals(0, repository.deleteCalls);
    }

    @Test
    void deletesExistingPlant() {
        FakePlantRepository repository = new FakePlantRepository();
        repository.plants.add(plant("plant-1", "Moni"));

        service(repository).deletePlant(
                updateInput("plant-1", "Moni", "monstera_deliciosa", "location-1", TODAY));

        assertEquals(1, repository.deleteCalls);
        assertTrue(repository.plants.isEmpty());
    }

    @Test
    void reportsUnknownPlantOnDelete() {
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> service(new FakePlantRepository()).deletePlant(
                        updateInput("missing", "Moni", "monstera_deliciosa", "location-1", TODAY)));

        assertEquals(List.of(UserCode.PLANT_NOT_FOUND), exception.getErrorCodes());
    }

    @Test
    void confirmsWateringAndUsesSelectedDate() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant existing = plant("plant-1", "Moni");
        repository.plants.add(existing);
        PlantWateringConfirmationInput input = new PlantWateringConfirmationInput(
                "plant-1", "Patricia", Optional.of(TODAY.minusDays(1)));

        Plant result = service(repository).setNewWateringDate(input);

        assertSame(existing, result);
        assertEquals(TODAY.minusDays(1), result.getLastWateredDate());
        assertEquals(1, repository.wateringDateUpdateCalls);
    }

    @Test
    void usesTodayWhenWateringConfirmationHasNoDate() {
        FakePlantRepository repository = new FakePlantRepository();
        repository.plants.add(plant("plant-1", "Moni"));

        Plant result = service(repository).setNewWateringDate(
                new PlantWateringConfirmationInput("plant-1", "Patricia", Optional.empty()));

        assertEquals(TODAY, result.getLastWateredDate());
    }

    @Test
    void rejectsFutureWateringConfirmationDate() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> service(new FakePlantRepository()).setNewWateringDate(
                        new PlantWateringConfirmationInput(
                                "plant-1", "Patricia", Optional.of(TODAY.plusDays(1)))));

        assertErrors(exception,
                new ValidationError("lastWateringDate", UserCode.LAST_WATERED_DATE_ERROR));
    }

    @Test
    void reportsUnknownPlantOnWateringConfirmation() {
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> service(new FakePlantRepository()).setNewWateringDate(
                        new PlantWateringConfirmationInput("missing", "Patricia", Optional.empty())));

        assertEquals(List.of(UserCode.PLANT_NOT_FOUND), exception.getErrorCodes());
    }

    private static void assertErrors(
            ValidationException exception,
            ValidationError... expected
    ) {
        assertEquals(List.of(expected), exception.getValidationErrors());
    }

    private static PlantCreateInput createInput(
            String name,
            String speciesId,
            String locationId,
            LocalDate lastWateredDate
    ) {
        return new PlantCreateInput(name, speciesId, locationId,
                lastWateredDate, "Notes", "Patricia");
    }

    private static PlantUpdateDeleteInput updateInput(
            String id,
            String name,
            String speciesId,
            String locationId,
            LocalDate lastWateredDate
    ) {
        return new PlantUpdateDeleteInput(id, name, speciesId, locationId,
                lastWateredDate, "Notes", "Patricia");
    }

    private static Plant plant(String id, String name) {
        Plant plant = Plant.createNew(name, "monstera_deliciosa", "location-1",
                TODAY, "Notes", "Patricia", TEST_CLOCK);
        plant.setId(id);
        return plant;
    }

    private static PlantService service(FakePlantRepository repository) {
        PlantSpecies speciesMonstera = species("monstera_deliciosa");
        PlantSpecies speciesPothos = species("pothos");
        PlantSpeciesService catalog = new PlantSpeciesService(
                new FakeDefaultSpeciesRepository(List.of(speciesMonstera, speciesPothos)),
                new FakeActiveSpeciesRepository(List.of(speciesMonstera, speciesPothos)),
                mock(PlantRepository.class), new PlantSpeciesValidatorService());
        LocationRepository locations = new FakeLocationRepository(List.of(
                location("location-1"), location("location-2")));
        PlantValidatorService validator = new PlantValidatorService(catalog, locations, TEST_CLOCK);
        return new PlantService(repository, validator, TEST_CLOCK);
    }

    private static PlantSpecies species(String id) {
        PlantSpecies species = new PlantSpecies();
        species.setSpeciesId(id);
        species.setName(id);
        return species;
    }

    private static Location location(String id) {
        Location location = Location.createNew("Location", id,
                LightLevel.PARTIAL_SHADE, TemperatureLevel.NORMAL, null, "test");
        location.setId(id);
        return location;
    }

    private static class FakeDefaultSpeciesRepository implements PlantSpeciesDefaultRepository {
        private final List<PlantSpecies> species;

        private FakeDefaultSpeciesRepository(List<PlantSpecies> species) {
            this.species = species;
        }

        @Override public List<PlantSpecies> findAllSpecies() { return species; }
        @Override public Optional<PlantSpecies> findSpeciesById(String id) {
            return species.stream().filter(item -> item.getSpeciesId().equals(id)).findFirst();
        }
        @Override public List<ApplicationWarning> getWarnings() { return List.of(); }
    }

    private static final class FakeActiveSpeciesRepository extends FakeDefaultSpeciesRepository
            implements PlantSpeciesRepository {
        private FakeActiveSpeciesRepository(List<PlantSpecies> species) { super(species); }
        @Override public List<ApplicationWarning> addPlantSpecies(PlantSpecies species) { return List.of(); }
        @Override public List<ApplicationWarning> updatePlantSpecies(PlantSpecies species) { return List.of(); }
        @Override public List<ApplicationWarning> deletePlantSpecies(PlantSpecies species) { return List.of(); }
        @Override public void replaceAllSpecies(List<PlantSpecies> replacement) { }
    }

    private static final class FakeLocationRepository implements LocationRepository {
        private final List<Location> locations;

        private FakeLocationRepository(List<Location> locations) {
            this.locations = locations;
        }

        @Override public LoadResult<Location> load() { return new LoadResult<>(List.of(), List.of()); }
        @Override public List<Location> findAllLocations() { return List.copyOf(locations); }
        @Override public Optional<Location> findLocationById(String id) {
            return locations.stream().filter(item -> item.getId().equals(id)).findFirst();
        }
        @Override public Location addLocation(Location location) { return location; }
        @Override public Location updateLocation(Location location, LocationUpdateDeleteInput input) {
            return location;
        }
        @Override public void deleteLocation(String id) { }
    }

    private static final class FakePlantRepository implements PlantRepository {
        private final List<Plant> plants = new ArrayList<>();
        private int addCalls;
        private int updateCalls;
        private int deleteCalls;
        private int wateringDateUpdateCalls;

        @Override public LoadResult<Plant> load() { return new LoadResult<>(List.of(), List.of()); }
        @Override public List<Plant> findAllPlants() { return List.copyOf(plants); }
        @Override public Optional<Plant> findPlantById(String id) {
            return plants.stream().filter(plant -> plant.getId().equals(id)).findFirst();
        }
        @Override public Plant addPlant(Plant plant) {
            addCalls++;
            plants.add(plant);
            return plant;
        }
        @Override public Plant updatePlant(Plant plant, PlantUpdateDeleteInput input) {
            updateCalls++;
            plant.setPersonalName(input.personalName());
            plant.setPlantSpeciesId(input.plantSpeciesId());
            plant.setLocationId(input.locationId());
            plant.setLastWateredDate(input.lastWateredDate());
            plant.setPlantNotes(input.plantNotes());
            plant.setUpdatedBy(input.updatedBy());
            return plant;
        }
        @Override public void deletePlant(String plantId) {
            deleteCalls++;
            plants.removeIf(plant -> plant.getId().equals(plantId));
        }
        @Override public Plant updatePlantWateringDate(
                Plant plant,
                PlantWateringConfirmationInput input
        ) {
            wateringDateUpdateCalls++;
            plant.setLastWateredDate(input.lastWateringDate().orElse(TODAY));
            plant.setUpdatedBy(input.updatedBy());
            return plant;
        }
    }
}

