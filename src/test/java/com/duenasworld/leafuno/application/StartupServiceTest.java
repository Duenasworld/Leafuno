package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.validation.PlantSpeciesValidatorService;
import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests that startup loading follows dependencies and combines loaded data and messages. */
class StartupServiceTest {

    @Test
    void loadsLocationsBeforePlantsAndCombinesAllResults() {
        List<String> calls = new ArrayList<>();
        PlantSpecies species = new PlantSpecies();
        species.setSpeciesId("species-1");
        Plant plant = new Plant();
        plant.setId("plant-1");
        Location location = new Location();
        location.setId("location-1");

        ApplicationWarning catalogWarning = new ApplicationWarning(UserCode.CATALOG_NOT_FOUND);
        ApplicationWarning locationWarning = new ApplicationWarning(UserCode.FILE_ENTRY_INVALID, "location-1");
        ApplicationWarning plantWarning = new ApplicationWarning(UserCode.FILE_ENTRY_INVALID, "plant-1");

        PlantSpeciesDefaultRepository defaultSpecies = new FakeDefaultSpeciesRepository(List.of(species), List.of(catalogWarning));
        PlantSpeciesRepository activeSpecies = new FakeActiveSpeciesRepository(List.of(species));
        PlantSpeciesService catalog = new PlantSpeciesService(defaultSpecies, activeSpecies,
                mock(PlantRepository.class), new PlantSpeciesValidatorService());
        LocationRepository locations = new FakeLocationRepository(location, locationWarning, calls);
        PlantRepository plants = new FakePlantRepository(plant, plantWarning, calls);

        StartupService service = new StartupService(catalog, locations, plants);
        LoadAllDataResult result = service.loadAllDataAtStart();

        assertEquals(List.of("locations", "plants"), calls);
        assertEquals(List.of(species), result.species());
        assertEquals(List.of(location), result.locations());
        assertEquals(List.of(plant), result.plants());
        assertEquals(List.of(catalogWarning, locationWarning, plantWarning), result.warnings());
    }

    private static class FakeDefaultSpeciesRepository implements PlantSpeciesDefaultRepository {
        private final List<PlantSpecies> species;
        private final List<ApplicationWarning> warnings;

        private FakeDefaultSpeciesRepository(List<PlantSpecies> species, List<ApplicationWarning> warnings) {
            this.species = species;
            this.warnings = warnings;
        }

        @Override public List<PlantSpecies> findAllSpecies() { return species; }
        @Override public Optional<PlantSpecies> findSpeciesById(String id) { return Optional.empty(); }
        @Override public List<ApplicationWarning> getWarnings() { return warnings; }
    }

    private static final class FakeActiveSpeciesRepository implements PlantSpeciesRepository {
        private final List<PlantSpecies> species;
        private FakeActiveSpeciesRepository(List<PlantSpecies> species) { this.species = species; }
        @Override public List<PlantSpecies> findAllSpecies() { return species; }
        @Override public Optional<PlantSpecies> findSpeciesById(String id) { return Optional.empty(); }
        @Override public List<ApplicationWarning> getWarnings() { return List.of(); }
        @Override public List<ApplicationWarning> addPlantSpecies(PlantSpecies species) { return List.of(); }
        @Override public List<ApplicationWarning> updatePlantSpecies(PlantSpecies species) { return List.of(); }
        @Override public List<ApplicationWarning> deletePlantSpecies(PlantSpecies species) { return List.of(); }
        @Override public void replaceAllSpecies(List<PlantSpecies> replacement) { }
    }

    private static final class FakeLocationRepository implements LocationRepository {
        private final Location location;
        private final ApplicationWarning warning;
        private final List<String> calls;
        private FakeLocationRepository(Location location, ApplicationWarning warning, List<String> calls) {
            this.location = location;
            this.warning = warning;
            this.calls = calls;
        }
        @Override public LoadResult<Location> load() {
            calls.add("locations");
            return new LoadResult<>(List.of(location), List.of(warning));
        }
        @Override public List<Location> findAllLocations() { return List.of(location); }
        @Override public Optional<Location> findLocationById(String id) { return Optional.empty(); }
        @Override public Location addLocation(Location item) { return item; }
        @Override public Location updateLocation(Location item, LocationUpdateDeleteInput input) {
            return item;
        }
        @Override public void deleteLocation(String id) { }
    }

    private static final class FakePlantRepository implements PlantRepository {
        private final Plant plant;
        private final ApplicationWarning warning;
        private final List<String> calls;
        private FakePlantRepository(Plant plant, ApplicationWarning warning, List<String> calls) {
            this.plant = plant;
            this.warning = warning;
            this.calls = calls;
        }
        @Override public LoadResult<Plant> load() {
            calls.add("plants");
            return new LoadResult<>(List.of(plant), List.of(warning));
        }
        @Override public List<Plant> findAllPlants() { return List.of(plant); }
        @Override public Optional<Plant> findPlantById(String id) { return Optional.empty(); }
        @Override public Plant addPlant(Plant item) { return item; }
        @Override public Plant updatePlant(Plant item, PlantUpdateDeleteInput input) {
            return item;
        }
        @Override public void deletePlant(String plantId) { }
        @Override public Plant updatePlantWateringDate(
                Plant item, PlantWateringConfirmationInput input) {
            return item;
        }
    }
}

