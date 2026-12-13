package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests each public LocationService operation independently. */
class LocationServiceTest {

    @Test
    void returnsAllLocationsFromRepository() {
        FakeLocationRepository repository = new FakeLocationRepository();
        Location expected = location("location-1", "Living room", "Window");
        repository.locations.add(expected);

        List<Location> result = service(repository).getAllLocations();

        assertEquals(List.of(expected), result);
    }

    @Test
    void findsLocationById() {
        FakeLocationRepository repository = new FakeLocationRepository();
        Location expected = location("location-1", "Living room", "Window");
        repository.locations.add(expected);

        Optional<Location> result = service(repository).findLocationById("location-1");

        assertTrue(result.isPresent());
        assertSame(expected, result.orElseThrow());
    }

    @Test
    void returnsEmptyWhenLocationIdDoesNotExist() {
        FakeLocationRepository repository = new FakeLocationRepository();

        Optional<Location> result = service(repository).findLocationById("unknown-plantId");

        assertTrue(result.isEmpty());
    }

    @Test
    void createsLocationAndReturnsRepositoryMessages() {
        FakeLocationRepository repository = new FakeLocationRepository();
        LocationService service = service(repository);
        LocationCreateInput input = new LocationCreateInput(
                "Living room", "Window", LightLevel.BRIGHT, TemperatureLevel.NORMAL,
                "Indirect daylight", "Patricia");

        CRUDResult<Location> result = service.createLocation(input);

        assertNotNull(result.entity().getId());
        assertEquals("Living room", result.entity().getRoomName());
        assertEquals("Window", result.entity().getSpotName());
        assertEquals(LightLevel.BRIGHT, result.entity().getLightLevel());
        assertEquals(TemperatureLevel.NORMAL, result.entity().getTemperatureLevel());
        assertEquals("Indirect daylight", result.entity().getLocationNotes());
        assertEquals(List.of(result.entity()), repository.locations);
        assertTrue(result.userMessages().isEmpty());
    }

    @Test
    void rejectsLocationWithBlankRequiredNamesBeforeSaving() {
        FakeLocationRepository repository = new FakeLocationRepository();
        LocationCreateInput input = new LocationCreateInput(
                " ", "", LightLevel.BRIGHT, TemperatureLevel.NORMAL, null, "Patricia");

        CRUDResult<Location> result = service(repository).createLocation(input);

        assertNull(result.entity());
        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.INPUT_DATA_MISSING, result.userMessages().getFirst().getErrorCode());
        assertEquals(OccuredAt.LOCATION_CREATE_PROCESS, result.userMessages().getFirst().getOccuredAt());
        assertEquals(0, repository.addCalls);
    }

    @Test
    void rejectsLocationNameLongerThanFortyCharactersBeforeSaving() {
        FakeLocationRepository repository = new FakeLocationRepository();
        LocationCreateInput input = new LocationCreateInput(
                "a".repeat(41), "Window", LightLevel.BRIGHT,
                TemperatureLevel.NORMAL, null, "Patricia");

        CRUDResult<Location> result = service(repository).createLocation(input);

        assertNull(result.entity());
        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.NAME_TOO_LONG, result.userMessages().getFirst().getErrorCode());
        assertEquals(OccuredAt.LOCATION_CREATE_PROCESS, result.userMessages().getFirst().getOccuredAt());
        assertEquals(0, repository.addCalls);
    }

    @Test
    void acceptsLocationNamesAtFortyCharacterLimit() {
        FakeLocationRepository repository = new FakeLocationRepository();
        String roomName = "r".repeat(40);
        String spotName = "s".repeat(40);
        LocationCreateInput input = new LocationCreateInput(
                roomName, spotName, LightLevel.BRIGHT, TemperatureLevel.NORMAL, null, "Patricia");

        CRUDResult<Location> result = service(repository).createLocation(input);

        assertNotNull(result.entity());
        assertEquals(roomName, result.entity().getRoomName());
        assertEquals(spotName, result.entity().getSpotName());
        assertEquals(1, repository.addCalls);
        assertTrue(result.userMessages().isEmpty());
    }

    @Test
    void updatesExistingLocationThroughRepository() {
        FakeLocationRepository repository = new FakeLocationRepository();
        Location existing = location("location-1", "Old room", "Old spot");
        repository.locations.add(existing);
        LocationUpdateDeleteInput input = new LocationUpdateDeleteInput(
                "location-1", "New room", "New spot", LightLevel.DIRECT_SUN,
                TemperatureLevel.WARM, "Patricia");

        CRUDResult<Location> result = service(repository).updateLocation(input);

        assertEquals(1, repository.updateCalls);
        assertSame(existing, result.entity());
        assertEquals("New room", result.entity().getRoomName());
        assertEquals("New spot", result.entity().getSpotName());
        assertEquals(LightLevel.DIRECT_SUN, result.entity().getLightLevel());
        assertEquals(TemperatureLevel.WARM, result.entity().getTemperatureLevel());
        assertTrue(result.userMessages().isEmpty());
    }

    @Test
    void doesNotCallRepositoryUpdateWhenLocationDoesNotExist() {
        FakeLocationRepository repository = new FakeLocationRepository();
        LocationUpdateDeleteInput input = new LocationUpdateDeleteInput(
                "missing-plantId", "Living room", "Window", LightLevel.BRIGHT,
                TemperatureLevel.NORMAL, "Patricia");

        CRUDResult<Location> result = service(repository).updateLocation(input);

        assertEquals(0, repository.updateCalls);
        assertNull(result.entity());
        assertFalse(result.userMessages().isEmpty());
    }

    @Test
    void rejectsInvalidLocationValuesOnUpdateBeforeCallingRepository() {
        FakeLocationRepository repository = new FakeLocationRepository();
        repository.locations.add(location("location-1", "Old room", "Old spot"));
        LocationUpdateDeleteInput input = new LocationUpdateDeleteInput(
                "location-1", " ", "s".repeat(41), LightLevel.BRIGHT,
                TemperatureLevel.NORMAL, "Patricia");

        CRUDResult<Location> result = service(repository).updateLocation(input);

        assertNull(result.entity());
        assertEquals(List.of(UserCode.INPUT_DATA_MISSING, UserCode.NAME_TOO_LONG),
                result.userMessages().stream().map(UserMessage::getErrorCode).toList());
        assertTrue(result.userMessages().stream()
                .allMatch(message -> message.getOccuredAt() == OccuredAt.LOCATION_UPDATE_PROCESS));
        assertEquals(0, repository.updateCalls);
    }

    @Test
    void deletesLocationWhenNoPlantsAreAssigned() {
        FakeLocationRepository repository = new FakeLocationRepository();
        repository.locations.add(location("location-1", "Living room", "Window"));

        CRUDResult<Location> result = service(repository).deleteLocation(
                new LocationUpdateDeleteInput("location-1", "Living room", "Window",
                        LightLevel.BRIGHT, TemperatureLevel.NORMAL, "Patricia"));

        assertNull(result.entity());
        assertTrue(result.userMessages().isEmpty());
        assertEquals(1, repository.deleteCalls);
        assertTrue(repository.locations.isEmpty());
    }

    @Test
    void preventsDeletingLocationWhenPlantsAreAssigned() {
        FakeLocationRepository locationRepository = new FakeLocationRepository();
        locationRepository.locations.add(location("location-1", "Living room", "Window"));
        FakePlantRepository plantRepository = new FakePlantRepository();
        plantRepository.plants.add(Plant.createNew("Moni", "monstera_deliciosa", "location-1",
                null, null, "Patricia", Clock.systemDefaultZone()));
        plantRepository.plants.add(Plant.createNew("Pilea", "pilea_peperomioides", "location-1",
                null, null, "Patricia", Clock.systemDefaultZone()));

        CRUDResult<Location> result = service(locationRepository, plantRepository)
                .deleteLocation(new LocationUpdateDeleteInput("location-1", "Living room", "Window",
                        LightLevel.BRIGHT, TemperatureLevel.NORMAL, "Patricia"));

        assertNull(result.entity());
        assertEquals(1, result.userMessages().size());
        assertEquals("Moni, Pilea", result.userMessages().getFirst().getAdditionalInformation());
        assertEquals(0, locationRepository.deleteCalls);
        assertEquals(1, locationRepository.locations.size());
    }

    @Test
    void returnsLocationNotFoundWithoutCallingRepositoryDelete() {
        FakeLocationRepository repository = new FakeLocationRepository();

        CRUDResult<Location> result = service(repository).deleteLocation(
                new LocationUpdateDeleteInput("missing-plantId", "Living room", "Window",
                        LightLevel.BRIGHT, TemperatureLevel.NORMAL, "Patricia"));

        assertNull(result.entity());
        assertFalse(result.userMessages().isEmpty());
        assertEquals(0, repository.deleteCalls);
    }

    private static Location location(String id, String roomName, String spotName) {
        Location location = Location.createNew(roomName, spotName, LightLevel.BRIGHT,
                TemperatureLevel.NORMAL, "Original note", "Patricia");
        location.setId(id);
        return location;
    }

    private static LocationService service(FakeLocationRepository repository) {
        return service(repository, new FakePlantRepository());
    }

    private static LocationService service(
            FakeLocationRepository locationRepository,
            FakePlantRepository plantRepository
    ) {
        return new LocationService(locationRepository, plantRepository, new LocationValidatorService());
    }

    private static final class FakeLocationRepository implements LocationRepository {
        private final List<Location> locations = new ArrayList<>();
        private int addCalls;
        private int updateCalls;
        private int deleteCalls;

        @Override
        public List<UserMessage> load() {
            return List.of();
        }

        @Override
        public List<Location> findAllLocations() {
            return List.copyOf(locations);
        }

        @Override
        public Optional<Location> findLocationById(String id) {
            return locations.stream().filter(location -> location.getId().equals(id)).findFirst();
        }

        @Override
        public List<UserMessage> addLocation(Location location) {
            addCalls++;
            locations.add(location);
            return List.of();
        }

        @Override
        public CRUDResult<Location> updateLocation(Location location, LocationUpdateDeleteInput input) {
            updateCalls++;
            location.setRoomName(input.roomName());
            location.setSpotName(input.spotName());
            location.setLightLevel(input.lightLevel());
            location.setTemperatureLevel(input.temperatureLevel());
            location.setUpdatedBy(input.updatedBy());
            return new CRUDResult<>(location, List.of());
        }

        @Override
        public CRUDResult<Location> deleteLocation(Location location, String modifiedBy) {
            deleteCalls++;
            locations.removeIf(existing -> existing.getId().equals(location.getId()));
            return new CRUDResult<>(null, List.of());
        }
    }

    private static final class FakePlantRepository implements PlantRepository {
        private final List<Plant> plants = new ArrayList<>();

        @Override public List<UserMessage> load() { return List.of(); }
        @Override public List<Plant> findAllPlants() { return List.copyOf(plants); }
        @Override public Optional<Plant> findPlantById(String id) {
            return plants.stream().filter(plant -> plant.getId().equals(id)).findFirst();
        }
        @Override public List<UserMessage> addPlant(Plant plant) { plants.add(plant); return List.of(); }
        @Override public CRUDResult<Plant> updatePlant(Plant plant, PlantUpdateDeleteInput input) {
            return new CRUDResult<>(plant, List.of());
        }
        @Override public CRUDResult<Plant> deletePlant(Plant plant, String modifiedBy) {
            return new CRUDResult<>(null, List.of());
        }
        @Override public CRUDResult<Plant> updatePlantWateringDate(
                Plant plant, PlantWateringConfirmationInput input) {
            return new CRUDResult<>(plant, List.of());
        }
    }
}
