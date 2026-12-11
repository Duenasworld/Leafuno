package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests that startup loading follows dependencies and combines loaded data and messages. */
class StartupServiceTest {

    @Test
    void loadsLocationsBeforePlantsAndCombinesAllResults() {
        List<String> calls = new ArrayList<>();
        PlantSpecies species = new PlantSpecies();
        species.setId("species-1");
        Plant plant = new Plant();
        plant.setId("plant-1");
        Location location = new Location();
        location.setId("location-1");

        UserMessage catalogMessage = message(UserCode.CATALOG_NOT_FOUND, OccuredAt.LOAD_CATALOG);
        UserMessage locationMessage = message(UserCode.FILE_LOAD_ERROR, OccuredAt.LOAD_LOCATIONS);
        UserMessage plantMessage = message(UserCode.FILE_LOAD_ERROR, OccuredAt.LOAD_PLANTS);

        PlantSpeciesRepository defaultSpecies = new FakeSpeciesRepository(List.of(species), List.of(catalogMessage));
        PlantSpeciesUserRepository userSpecies = new FakeUserSpeciesRepository();
        PlantSpeciesService catalog = new PlantSpeciesService(defaultSpecies, userSpecies);
        LocationRepository locations = new FakeLocationRepository(location, locationMessage, calls);
        PlantRepository plants = new FakePlantRepository(plant, plantMessage, calls);

        StartupService service = new StartupService(catalog, locations, plants);
        LoadAllDataResult result = service.loadAllDataAtStart();

        assertEquals(List.of("locations", "plants"), calls);
        assertEquals(List.of(species), result.species());
        assertEquals(List.of(location), result.locations());
        assertEquals(List.of(plant), result.plants());
        assertEquals(List.of(catalogMessage, locationMessage, plantMessage), result.userMessages());
    }

    private static UserMessage message(UserCode code, OccuredAt occurredAt) {
        return new UserMessage(UserMessage.Type.WARNING, code, occurredAt, "test");
    }

    private static class FakeSpeciesRepository implements PlantSpeciesRepository {
        private final List<PlantSpecies> species;
        private final List<UserMessage> messages;

        private FakeSpeciesRepository(List<PlantSpecies> species, List<UserMessage> messages) {
            this.species = species;
            this.messages = messages;
        }

        @Override public List<PlantSpecies> findAllSpecies() { return species; }
        @Override public Optional<PlantSpecies> findSpeciesById(String id) { return Optional.empty(); }
        @Override public List<UserMessage> getMessages() { return messages; }
    }

    private static final class FakeUserSpeciesRepository extends FakeSpeciesRepository
            implements PlantSpeciesUserRepository {
        private FakeUserSpeciesRepository() { super(List.of(), List.of()); }
        @Override public List<UserMessage> addPlantSpecies(PlantSpecies species) { return List.of(); }
        @Override public List<UserMessage> updatePlantSpecies(PlantSpecies species) { return List.of(); }
        @Override public List<UserMessage> deletePlantSpecies(PlantSpecies species) { return List.of(); }
    }

    private static final class FakeLocationRepository implements LocationRepository {
        private final Location location;
        private final UserMessage message;
        private final List<String> calls;
        private FakeLocationRepository(Location location, UserMessage message, List<String> calls) {
            this.location = location;
            this.message = message;
            this.calls = calls;
        }
        @Override public List<UserMessage> load() { calls.add("locations"); return List.of(message); }
        @Override public List<Location> findAllLocations() { return List.of(location); }
        @Override public Optional<Location> findLocationById(String id) { return Optional.empty(); }
        @Override public List<UserMessage> addLocation(Location item) { return List.of(); }
        @Override public CRUDResult<Location> updateLocation(Location item, LocationUpdateDeleteInput input) {
            return new CRUDResult<>(item, List.of());
        }
        @Override public CRUDResult<Location> deleteLocation(Location item, String modifiedBy) {
            return new CRUDResult<>(null, List.of());
        }
    }

    private static final class FakePlantRepository implements PlantRepository {
        private final Plant plant;
        private final UserMessage message;
        private final List<String> calls;
        private FakePlantRepository(Plant plant, UserMessage message, List<String> calls) {
            this.plant = plant;
            this.message = message;
            this.calls = calls;
        }
        @Override public List<UserMessage> load() { calls.add("plants"); return List.of(message); }
        @Override public List<Plant> findAllPlants() { return List.of(plant); }
        @Override public Optional<Plant> findPlantById(String id) { return Optional.empty(); }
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
    }
}
