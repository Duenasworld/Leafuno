package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests each public PlantService operation independently. */
class PlantServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);
    private static final Clock TEST_CLOCK = Clock.fixed(
            TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);


    @Test
    void returnsAllPlantsFromRepository() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant expected = plant("plant-1", "Moni");
        repository.plants.add(expected);

        List<Plant> result = service(repository).getAllPlants();

        assertEquals(List.of(expected), result);
    }

    @Test
    void findsPlantById() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant expected = plant("plant-1", "Moni");
        repository.plants.add(expected);

        Optional<Plant> result = service(repository).findPlantById("plant-1");

        assertTrue(result.isPresent());
        assertSame(expected, result.orElseThrow());
    }

    @Test
    void returnsEmptyWhenPlantIdDoesNotExist() {
        FakePlantRepository repository = new FakePlantRepository();

        Optional<Plant> result = service(repository).findPlantById("unknown-plantId");

        assertTrue(result.isEmpty());
    }

    @Test
    void createsPlantAndReturnsRepositoryMessages() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantService service = service(repository);
        PlantCreateInput input = new PlantCreateInput(
                "Moni", "monstera_deliciosa", "location-1", LocalDate.of(2026, 12, 1),
                "Near the window", "Patricia");

        CRUDResult<Plant> result = service.createPlant(input);

        assertNotNull(result.entity().getId());
        assertEquals("Moni", result.entity().getPersonalName());
        assertEquals("monstera_deliciosa", result.entity().getPlantSpeciesId());
        assertEquals("location-1", result.entity().getLocationId());
        assertEquals(input.lastWateredDate(), result.entity().getLastWateredDate());
        assertEquals("Near the window", result.entity().getPlantNotes());
        assertEquals(List.of(result.entity()), repository.plants);
        assertTrue(result.userMessages().isEmpty());
    }

    @Test
    void updatesExistingPlantThroughRepository() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant existing = plant("plant-1", "Old name");
        repository.plants.add(existing);
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                "plant-1", "New name", "pothos", "location-2",
                LocalDate.of(2026, 12, 2), "Updated note", "Patricia");

        CRUDResult<Plant> result = service(repository).updatePlant(input);

        assertEquals(1, repository.updateCalls);
        assertSame(existing, result.entity());
        assertEquals("New name", result.entity().getPersonalName());
        assertEquals("pothos", result.entity().getPlantSpeciesId());
        assertEquals("location-2", result.entity().getLocationId());
        assertEquals(input.lastWateredDate(), result.entity().getLastWateredDate());
        assertEquals("Updated note", result.entity().getPlantNotes());
        assertTrue(result.userMessages().isEmpty());
    }

    @Test
    void doesNotCallRepositoryUpdateWhenPlantDoesNotExist() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                "missing-plantId", "Moni", "monstera_deliciosa", "location-1",
                LocalDate.of(2026, 12, 2), "Note", "Patricia");

        CRUDResult<Plant> result = service(repository).updatePlant(input);

        assertEquals(0, repository.updateCalls);
        assertNull(result.entity());
        assertFalse(result.userMessages().isEmpty());
    }

    @Test
    void deletesExistingPlantThroughRepository() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant existing = plant("plant-1", "Moni");
        repository.plants.add(existing);
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                "plant-1", "Moni", "monstera_deliciosa", "location-1",
                LocalDate.of(2026, 12, 1), "Note", "Patricia");

        CRUDResult<Plant> result = service(repository).deletePlant(input);

        assertEquals(1, repository.deleteCalls);
        assertNull(result.entity());
        assertTrue(result.userMessages().isEmpty());
        assertTrue(repository.plants.isEmpty());
    }

    @Test
    void doesNotCallRepositoryDeleteWhenPlantDoesNotExist() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                "missing-plantId", "Moni", "monstera_deliciosa", "location-1",
                LocalDate.of(2026, 12, 1), "Note", "Patricia");

        CRUDResult<Plant> result = service(repository).deletePlant(input);

        assertEquals(0, repository.deleteCalls);
        assertNull(result.entity());
        assertFalse(result.userMessages().isEmpty());
    }

    @Test
    void setsWateringDateThroughRepository() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant existing = plant("plant-1", "Moni");
        repository.plants.add(existing);
        PlantWateringConfirmationInput input = new PlantWateringConfirmationInput(
                "plant-1", "Patricia", Optional.of(LocalDate.of(2026, 12, 9)));

        CRUDResult<Plant> result = service(repository).setNewWateringDate(input);

        assertEquals(1, repository.wateringDateUpdateCalls);
        assertSame(existing, repository.wateringPlant);
        assertSame(input, repository.wateringInput);
        assertEquals(LocalDate.of(2026, 12, 9), result.entity().getLastWateredDate());
        assertTrue(result.userMessages().isEmpty());
    }

    @Test
    void returnsPlantNotFoundMessageWhenConfirmingWateringForUnknownPlant() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantWateringConfirmationInput input = new PlantWateringConfirmationInput(
                "unknown-plant", "Patricia", Optional.empty());

        CRUDResult<Plant> result = service(repository).setNewWateringDate(input);

        assertEquals(0, repository.wateringDateUpdateCalls);
        assertNull(result.entity());
        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.PLANT_NOT_FOUND, result.userMessages().getFirst().getErrorCode());
    }

    @Test
    void rejectsMissingRequiredFieldsBeforeCreatingPlant() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantCreateInput input = new PlantCreateInput(
                " ", "", "", null, null, "Patricia");

        CRUDResult<Plant> result = service(repository).createPlant(input);

        assertNull(result.entity());
        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.INPUT_DATA_MISSING, result.userMessages().getFirst().getErrorCode());
        assertEquals(OccuredAt.PLANT_CREATE_PROCESS, result.userMessages().getFirst().getOccuredAt());
        assertEquals(0, repository.addCalls);
    }

    @Test
    void rejectsUnknownSpeciesBeforeCreatingPlant() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantCreateInput input = new PlantCreateInput(
                "Moni", "unknown-species", "location-1", null, null, "Patricia");

        CRUDResult<Plant> result = service(repository).createPlant(input);

        assertEquals(UserCode.PLANT_SPECIES_NOT_FOUND, result.userMessages().getFirst().getErrorCode());
        assertEquals(OccuredAt.PLANT_CREATE_PROCESS, result.userMessages().getFirst().getOccuredAt());
        assertEquals(0, repository.addCalls);
    }

    @Test
    void rejectsUnknownLocationBeforeCreatingPlant() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantCreateInput input = new PlantCreateInput(
                "Moni", "monstera_deliciosa", "unknown-location", null, null, "Patricia");

        CRUDResult<Plant> result = service(repository).createPlant(input);

        assertEquals(UserCode.PLANT_LOCATION_NOT_FOUND, result.userMessages().getFirst().getErrorCode());
        assertEquals("Location ID: unknown-location",
                result.userMessages().getFirst().getAdditionalInformation());
        assertEquals(0, repository.addCalls);
    }

    @Test
    void rejectsFutureWateringDateBeforeCreatingPlant() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantCreateInput input = new PlantCreateInput(
                "Moni", "monstera_deliciosa", "location-1", TODAY.plusDays(1), null, "Patricia");

        CRUDResult<Plant> result = service(repository).createPlant(input);

        assertEquals(UserCode.LAST_WATERED_DATE_IN_FUTURE, result.userMessages().getFirst().getErrorCode());
        assertEquals(0, repository.addCalls);
    }

    @Test
    void rejectsPlantNameLongerThanFortyCharacters() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantCreateInput input = new PlantCreateInput(
                "a".repeat(41), "monstera_deliciosa", "location-1", null, null, "Patricia");

        CRUDResult<Plant> result = service(repository).createPlant(input);

        assertEquals(UserCode.NAME_TOO_LONG, result.userMessages().getFirst().getErrorCode());
        assertEquals(0, repository.addCalls);
    }

    @Test
    void acceptsPlantNameAtFortyCharacterLimit() {
        FakePlantRepository repository = new FakePlantRepository();
        String name = "a".repeat(40);
        PlantCreateInput input = new PlantCreateInput(
                name, "monstera_deliciosa", "location-1", null, null, "Patricia");

        CRUDResult<Plant> result = service(repository).createPlant(input);

        assertEquals(name, result.entity().getPersonalName());
        assertEquals(TODAY, result.entity().getLastWateredDate());
        assertEquals(1, repository.addCalls);
    }

    @Test
    void updateUsesTheSameValidationsAndUpdateMessageContext() {
        FakePlantRepository repository = new FakePlantRepository();
        repository.plants.add(plant("plant-1", "Moni"));
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                "plant-1", "a".repeat(41), "unknown-species", "unknown-location",
                TODAY.plusDays(1), null, "Patricia");

        CRUDResult<Plant> result = service(repository).updatePlant(input);

        assertNull(result.entity());
        assertEquals(List.of(
                UserCode.PLANT_SPECIES_NOT_FOUND,
                UserCode.PLANT_LOCATION_NOT_FOUND,
                UserCode.LAST_WATERED_DATE_IN_FUTURE,
                UserCode.NAME_TOO_LONG
        ), result.userMessages().stream().map(UserMessage::getErrorCode).toList());
        assertTrue(result.userMessages().stream()
                .allMatch(message -> message.getOccuredAt() == OccuredAt.PLANT_UPDATE_PROCESS));
        assertEquals(0, repository.updateCalls);
    }

    @Test
    void requiresAuditUserOnCreateAndUpdate() {
        FakePlantRepository createRepository = new FakePlantRepository();
        PlantCreateInput createInput = new PlantCreateInput(
                "Moni", "monstera_deliciosa", "location-1", null, null, " ");

        CRUDResult<Plant> createResult = service(createRepository).createPlant(createInput);

        assertEquals(UserCode.INPUT_DATA_MISSING, createResult.userMessages().getFirst().getErrorCode());
        assertEquals(0, createRepository.addCalls);

        FakePlantRepository updateRepository = new FakePlantRepository();
        updateRepository.plants.add(plant("plant-1", "Moni"));
        PlantUpdateDeleteInput updateInput = new PlantUpdateDeleteInput(
                "plant-1", "Moni", "monstera_deliciosa", "location-1", null, null, " ");

        CRUDResult<Plant> updateResult = service(updateRepository).updatePlant(updateInput);

        assertEquals(UserCode.INPUT_DATA_MISSING, updateResult.userMessages().getFirst().getErrorCode());
        assertEquals(0, updateRepository.updateCalls);
    }
    private static Plant plant(String id, String name) {
        Plant plant = Plant.createNew(
                name,
                "monstera_deliciosa",
                "location-1",
                LocalDate.of(2026, 12, 1),
                "Note",
                "Patricia",
                TEST_CLOCK
        );
        plant.setId(id);
        return plant;
    }

    private static PlantService service(FakePlantRepository repository) {
        PlantSpecies monstera = species("monstera_deliciosa");
        PlantSpecies pothos = species("pothos");
        PlantSpeciesService catalog = new PlantSpeciesService(
                new FakeSpeciesRepository(List.of(monstera, pothos)),
                new FakeUserSpeciesRepository());
        LocationRepository locations = new FakeLocationRepository(List.of(
                location("location-1"), location("location-2")));
        return new PlantService(repository,
                new PlantValidatorService(catalog, locations, TEST_CLOCK), TEST_CLOCK);
    }

    private static PlantSpecies species(String id) {
        PlantSpecies species = new PlantSpecies();
        species.setId(id);
        species.setName(id);
        return species;
    }

    private static Location location(String id) {
        Location location = Location.createNew(
                "Room", id, LightLevel.PARTIAL_SHADE, TemperatureLevel.NORMAL, null, "test");
        location.setId(id);
        return location;
    }

    private static class FakeSpeciesRepository implements PlantSpeciesRepository {
        private final List<PlantSpecies> species;

        private FakeSpeciesRepository(List<PlantSpecies> species) {
            this.species = species;
        }

        @Override public List<PlantSpecies> findAllSpecies() { return species; }
        @Override public Optional<PlantSpecies> findSpeciesById(String id) {
            return species.stream().filter(item -> item.getId().equals(id)).findFirst();
        }
        @Override public List<UserMessage> getMessages() { return List.of(); }
    }

    private static final class FakeUserSpeciesRepository extends FakeSpeciesRepository
            implements PlantSpeciesUserRepository {
        private FakeUserSpeciesRepository() {
            super(List.of());
        }

        @Override public List<UserMessage> addPlantSpecies(PlantSpecies species) { return List.of(); }
        @Override public List<UserMessage> updatePlantSpecies(PlantSpecies species) { return List.of(); }
        @Override public List<UserMessage> deletePlantSpecies(PlantSpecies species) { return List.of(); }
    }

    private static final class FakeLocationRepository implements LocationRepository {
        private final List<Location> locations;

        private FakeLocationRepository(List<Location> locations) {
            this.locations = locations;
        }

        @Override public List<UserMessage> load() { return List.of(); }
        @Override public List<Location> findAllLocations() { return List.copyOf(locations); }
        @Override public Optional<Location> findLocationById(String id) {
            return locations.stream().filter(item -> item.getId().equals(id)).findFirst();
        }
        @Override public List<UserMessage> addLocation(Location location) { return List.of(); }
        @Override public CRUDResult<Location> updateLocation(Location location, LocationUpdateDeleteInput input) {
            return new CRUDResult<>(location, List.of());
        }
        @Override public CRUDResult<Location> deleteLocation(Location location, String modifiedBy) {
            return new CRUDResult<>(null, List.of());
        }
    }
    private static final class FakePlantRepository implements PlantRepository {
        private final List<Plant> plants = new ArrayList<>();
        private int addCalls;
        private int updateCalls;
        private int deleteCalls;
        private int wateringDateUpdateCalls;
        private Plant wateringPlant;
        private PlantWateringConfirmationInput wateringInput;

        @Override
        public List<UserMessage> load() {
            return List.of();
        }

        @Override
        public List<Plant> findAllPlants() {
            return List.copyOf(plants);
        }

        @Override
        public Optional<Plant> findPlantById(String id) {
            return plants.stream().filter(plant -> plant.getId().equals(id)).findFirst();
        }

        @Override
        public List<UserMessage> addPlant(Plant plant) {
            addCalls++;
            plants.add(plant);
            return List.of();
        }

        @Override
        public CRUDResult<Plant> updatePlant(Plant plant, PlantUpdateDeleteInput input) {
            updateCalls++;
            plant.setPersonalName(input.personalName());
            plant.setPlantSpeciesId(input.plantSpeciesId());
            plant.setLocationId(input.locationId());
            plant.setLastWateredDate(input.lastWateredDate());
            plant.setPlantNotes(input.plantNotes());
            plant.setUpdatedBy(input.updatedBy());
            return new CRUDResult<>(plant, List.of());
        }

        @Override
        public CRUDResult<Plant> deletePlant(Plant plant, String modifiedBy) {
            deleteCalls++;
            plants.removeIf(existing -> existing.getId().equals(plant.getId()));
            return new CRUDResult<>(null, List.of());
        }

        @Override
        public CRUDResult<Plant> updatePlantWateringDate(
                Plant plant,
                PlantWateringConfirmationInput input
        ) {
            wateringDateUpdateCalls++;
            wateringPlant = plant;
            wateringInput = input;
            plant.setLastWateredDate(input.lastWateringDate().orElseGet(LocalDate::now));
            plant.setUpdatedBy(input.updatedBy());
            return new CRUDResult<>(plant, List.of());
        }
    }
}
