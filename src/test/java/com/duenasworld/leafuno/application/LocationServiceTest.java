package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.application.validation.LocationValidatorService;
import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.ValidationError;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocationServiceTest {

    @Test
    void returnsAllLocationsFromRepository() {
        FakeLocationRepository repository = new FakeLocationRepository();
        Location expected = location("Living room", "Window");
        repository.locations.add(expected);

        assertEquals(List.of(expected), service(repository).getAllLocations());
    }

    @Test
    void findsLocationById() {
        FakeLocationRepository repository = new FakeLocationRepository();
        Location expected = location("Living room", "Window");
        repository.locations.add(expected);

        assertSame(expected, service(repository).findLocationById("location-1").orElseThrow());
    }

    @Test
    void createsLocationAndReturnsItAfterSaving() {
        FakeLocationRepository repository = new FakeLocationRepository();
        LocationCreateInput input = createInput("Living room", "Window");

        Location created = service(repository).createLocation(input);

        assertEquals("Living room", created.getLocationName());
        assertEquals("Window", created.getSpotName());
        assertEquals(LightLevel.BRIGHT, created.getLightLevel());
        assertEquals(1, repository.addCalls);
        assertSame(created, repository.locations.getFirst());
    }

    @Test
    void rejectsMissingLocationFieldsAndDoesNotSave() {
        FakeLocationRepository repository = new FakeLocationRepository();
        LocationCreateInput input = new LocationCreateInput(
                " ", null, null, null, null, "Patricia");

        ValidationException exception = assertThrows(ValidationException.class,
                () -> service(repository).createLocation(input));

        assertEquals(List.of(
                new ValidationError("locationName", UserCode.INPUT_DATA_MISSING),
                new ValidationError("lightLevel", UserCode.INPUT_DATA_MISSING),
                new ValidationError("temperatureLevel", UserCode.INPUT_DATA_MISSING)
        ), exception.getValidationErrors());
        assertEquals(0, repository.addCalls);
    }

    @Test
    void updatesExistingLocation() {
        FakeLocationRepository repository = new FakeLocationRepository();
        Location existing = location("Old location", "Old spot");
        repository.locations.add(existing);

        Location updated = service(repository).updateLocation(
                updateInput("location-1", "New location", "New spot"));

        assertSame(existing, updated);
        assertEquals("New location", updated.getLocationName());
        assertEquals("New spot", updated.getSpotName());
        assertEquals(1, repository.updateCalls);
    }

    @Test
    void rejectsInvalidUpdateFieldsBeforeRepositoryUpdate() {
        FakeLocationRepository repository = new FakeLocationRepository();
        repository.locations.add(location("Existing", null));

        ValidationException exception = assertThrows(ValidationException.class,
                () -> service(repository).updateLocation(
                        updateInput("location-1", " ", "Window")));

        assertEquals(List.of(
                new ValidationError("locationName", UserCode.INPUT_DATA_MISSING)
        ), exception.getValidationErrors());
        assertEquals(0, repository.updateCalls);
    }

    @Test
    void reportsUnknownLocationOnUpdate() {
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> service(new FakeLocationRepository()).updateLocation(
                        updateInput("missing", "Living room", null)));

        assertEquals(List.of(UserCode.LOCATION_NOT_FOUND), exception.getErrorCodes());
    }

    @Test
    void deletesLocationWhenNoPlantsAreAssigned() {
        FakeLocationRepository repository = new FakeLocationRepository();
        repository.locations.add(location("Living room", "Window"));

        service(repository).deleteLocation(updateInput("location-1", "Living room", "Window"));

        assertEquals(1, repository.deleteCalls);
        assertTrue(repository.locations.isEmpty());
    }

    @Test
    void conflictIncludesNamesOfPlantsAssignedToLocation() {
        FakeLocationRepository locations = new FakeLocationRepository();
        locations.locations.add(location("Living room", "Window"));
        FakePlantRepository plants = new FakePlantRepository();
        plants.plants.add(plantAt("Moni", "location-1"));
        plants.plants.add(plantAt("Pilea", "location-1"));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> service(locations, plants).deleteLocation(
                        updateInput("location-1", "Living room", "Window")));

        assertEquals(List.of(UserCode.LOCATION_HAS_STILL_PLANTS), exception.getErrorCodes());
        assertEquals(List.of("Moni", "Pilea"), exception.getRelatedItems());
        assertEquals(0, locations.deleteCalls);
    }

    @Test
    void reportsUnknownLocationOnDelete() {
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> service(new FakeLocationRepository()).deleteLocation(
                        updateInput("missing", "Living room", null)));

        assertEquals(List.of(UserCode.LOCATION_NOT_FOUND), exception.getErrorCodes());
    }

    private static LocationCreateInput createInput(String locationName, String spotName) {
        return new LocationCreateInput(
                locationName, spotName, LightLevel.BRIGHT, TemperatureLevel.NORMAL,
                null, "Patricia");
    }

    private static LocationUpdateDeleteInput updateInput(
            String id,
            String locationName,
            String spotName
    ) {
        return new LocationUpdateDeleteInput(
                id, locationName, spotName, LightLevel.BRIGHT,
                TemperatureLevel.NORMAL, "Notes", "Patricia");
    }

    private static Location location(String locationName, String spotName) {
        Location location = Location.createNew(
                locationName, spotName, LightLevel.BRIGHT,
                TemperatureLevel.NORMAL, "Notes", "Patricia");
        location.setId("location-1");
        return location;
    }

    private static Plant plantAt(String name, String locationId) {
        return Plant.createNew(name, "monstera_deliciosa", locationId,
                null, null, "Patricia", Clock.systemDefaultZone());
    }

    private static LocationService service(FakeLocationRepository locations) {
        return service(locations, new FakePlantRepository());
    }

    private static LocationService service(
            FakeLocationRepository locations,
            FakePlantRepository plants
    ) {
        return new LocationService(locations, new LocationValidatorService(), plants);
    }

    private static final class FakeLocationRepository implements LocationRepository {
        private final List<Location> locations = new ArrayList<>();
        private int addCalls;
        private int updateCalls;
        private int deleteCalls;

        @Override public LoadResult<Location> load() { return new LoadResult<>(List.of(), List.of()); }
        @Override public List<Location> findAllLocations() { return List.copyOf(locations); }
        @Override public Optional<Location> findLocationById(String id) {
            return locations.stream().filter(location -> location.getId().equals(id)).findFirst();
        }
        @Override public Location addLocation(Location location) {
            addCalls++;
            locations.add(location);
            return location;
        }
        @Override public Location updateLocation(Location location, LocationUpdateDeleteInput input) {
            updateCalls++;
            location.setLocationName(input.locationName());
            location.setSpotName(input.spotName());
            location.setLightLevel(input.lightLevel());
            location.setTemperatureLevel(input.temperatureLevel());
            location.setLocationNotes(input.locationNotes());
            location.setUpdatedBy(input.updatedBy());
            return location;
        }
        @Override public void deleteLocation(String id) {
            deleteCalls++;
            locations.removeIf(location -> location.getId().equals(id));
        }
    }

    private static final class FakePlantRepository implements PlantRepository {
        private final List<Plant> plants = new ArrayList<>();

        @Override public LoadResult<Plant> load() { return new LoadResult<>(List.of(), List.of()); }
        @Override public List<Plant> findAllPlants() { return List.copyOf(plants); }
        @Override public Optional<Plant> findPlantById(String id) {
            return plants.stream().filter(plant -> plant.getId().equals(id)).findFirst();
        }
        @Override public Plant addPlant(Plant plant) { return plant; }
        @Override public Plant updatePlant(Plant plant, PlantUpdateDeleteInput input) {
            return plant;
        }
        @Override public void deletePlant(String plantId) {
            plants.removeIf(plant -> plant.getId().equals(plantId));
        }
        @Override public Plant updatePlantWateringDate(
                Plant plant,
                PlantWateringConfirmationInput input
        ) {
            return plant;
        }
    }
}
