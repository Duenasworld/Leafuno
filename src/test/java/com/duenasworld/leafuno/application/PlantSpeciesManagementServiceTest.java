package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.application.dto.PlantSpeciesCreateInput;
import com.duenasworld.leafuno.application.dto.PlantSpeciesUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.application.validation.PlantSpeciesValidatorService;
import com.duenasworld.leafuno.domain.errorHandling.ConflictException;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.SystemException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.ValidationException;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlantSpeciesManagementServiceTest {

    @Test
    void createsAndPersistsAValidSpecies() {
        Fixture fixture = new Fixture();

        PlantSpecies created = fixture.service.createPlantSpecies(createInput());

        assertEquals("Bogenhanf", created.getName());
        assertEquals(1, fixture.activeRepository.addCalls);
        assertEquals(Optional.of(created), fixture.activeRepository.findSpeciesById(created.getSpeciesId()));
    }

    @Test
    void rejectsInvalidCreateWithoutSaving() {
        Fixture fixture = new Fixture();

        assertThrows(ValidationException.class,
                () -> fixture.service.createPlantSpecies(createInput(" ", "")));

        assertEquals(0, fixture.activeRepository.addCalls);
    }

    @Test
    void updatesSpeciesAndKeepsItsIdAndCreationMetadata() {
        Fixture fixture = new Fixture();
        PlantSpecies existing = species("species-1", "Old name");
        fixture.activeRepository.put(existing);
        LocalDateTime createdAt = existing.getCreationDateTime();

        PlantSpecies updated = fixture.service.updatePlantSpecies(updateInput("species-1", "New name"));

        assertEquals("species-1", updated.getSpeciesId());
        assertEquals("New name", updated.getName());
        assertEquals(createdAt, updated.getCreationDateTime());
        assertEquals("Original creator", updated.getCreatedBy());
        assertEquals("Patricia", updated.getUpdatedBy());
        assertEquals(1, fixture.activeRepository.updateCalls);
    }

    @Test
    void rejectsUpdateForUnknownSpecies() {
        Fixture fixture = new Fixture();

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> fixture.service.updatePlantSpecies(updateInput("missing", "New name")));

        assertEquals(List.of(UserCode.PLANT_SPECIES_NOT_FOUND), exception.getErrorCodes());
        assertEquals(0, fixture.activeRepository.updateCalls);
    }

    @Test
    void deletesSpeciesThatNoPlantUses() {
        Fixture fixture = new Fixture();
        fixture.activeRepository.put(species("species-1", "Bogenhanf"));

        fixture.service.deletePlantSpecies(deleteInput("species-1"));

        assertTrue(fixture.activeRepository.findSpeciesById("species-1").isEmpty());
        assertEquals(1, fixture.activeRepository.deleteCalls);
    }

    @Test
    void blocksDeletionWhenPlantsStillUseSpecies() {
        Fixture fixture = new Fixture();
        fixture.activeRepository.put(species("species-1", "Bogenhanf"));
        fixture.plantRepository.plants.add(plant("Moni", "species-1"));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> fixture.service.deletePlantSpecies(deleteInput("species-1")));

        assertEquals(UserCode.PLANT_SPECIES_HAS_STILL_PLANTS, exception.getErrorCodes().getFirst());
        assertEquals(List.of("Moni"), exception.getRelatedItems());
        assertEquals(0, fixture.activeRepository.deleteCalls);
    }

    @Test
    void reportsUnknownSpeciesOnDelete() {
        Fixture fixture = new Fixture();

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> fixture.service.deletePlantSpecies(deleteInput("missing")));

        assertEquals(List.of(UserCode.PLANT_SPECIES_NOT_FOUND), exception.getErrorCodes());
        assertEquals(0, fixture.activeRepository.deleteCalls);
    }

    @Test
    void resetsActiveCatalogToDefaults() {
        Fixture fixture = new Fixture();
        fixture.activeRepository.put(species("custom", "Custom species"));
        fixture.defaultRepository.species.add(species("default-1", "Default species"));
        fixture.plantRepository.plants.add(plant("Moni", "default-1"));

        fixture.service.resetToDefaultCatalog();

        assertEquals(List.of("default-1"), fixture.activeRepository.findAllSpecies().stream()
                .map(PlantSpecies::getSpeciesId).toList());
        assertEquals(1, fixture.activeRepository.replaceAllCalls);
    }

    @Test
    void blocksResetWhenAPlantUsesCustomSpecies() {
        Fixture fixture = new Fixture();
        fixture.activeRepository.put(species("custom", "Custom species"));
        fixture.defaultRepository.species.add(species("default-1", "Default species"));
        fixture.plantRepository.plants.add(plant("Pilea", "custom"));

        ConflictException exception = assertThrows(ConflictException.class,
                fixture.service::resetToDefaultCatalog);

        assertEquals(UserCode.PLANT_SPECIES_HAS_STILL_PLANTS, exception.getErrorCodes().getFirst());
        assertEquals(List.of("Pilea"), exception.getRelatedItems());
        assertEquals(0, fixture.activeRepository.replaceAllCalls);
    }

    @Test
    void rejectsResetWhenDefaultCatalogIsEmpty() {
        Fixture fixture = new Fixture();

        SystemException exception = assertThrows(SystemException.class,
                fixture.service::resetToDefaultCatalog);

        assertEquals(List.of(UserCode.CATALOG_STRUCTURE_INVALID), exception.getErrorCodes());
        assertEquals(0, fixture.activeRepository.replaceAllCalls);
    }

    private static PlantSpeciesCreateInput createInput() {
        return new PlantSpeciesCreateInput(
                "Bogenhanf", "Dracaena trifasciata", List.of(), null,
                LightLevel.BRIGHT, TemperatureLevel.NORMAL, null, 14,
                null, null, null, null, null, null, "Patricia", List.of());
    }

    private static PlantSpeciesCreateInput createInput(String name, String botanicalName) {
        PlantSpeciesCreateInput valid = createInput();
        return new PlantSpeciesCreateInput(name, botanicalName, valid.synonyms(), valid.family(),
                valid.lightLevel(), valid.temperatureLevel(), valid.humidityLevel(),
                valid.baseIntervalDays(), valid.idealLocationDetail(), valid.preferredTemperatureRange(),
                valid.wateringIntervalPractice(), valid.wateringCheckAlternative(), valid.description(),
                valid.careNote(), valid.userName(), valid.sources());
    }

    private static PlantSpeciesUpdateDeleteInput updateInput(String id, String name) {
        return new PlantSpeciesUpdateDeleteInput(id, name, "Dracaena trifasciata", List.of(), null,
                LightLevel.BRIGHT, TemperatureLevel.NORMAL, null, 14,
                null, null, null, null, null, null, "Patricia", List.of());
    }

    private static PlantSpeciesUpdateDeleteInput deleteInput(String id) {
        return new PlantSpeciesUpdateDeleteInput(id, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, "Patricia", null);
    }

    private static PlantSpecies species(String id, String name) {
        PlantSpecies species = new PlantSpecies();
        species.setSpeciesId(id);
        species.setName(name);
        species.setBotanicalName("Botanical " + id);
        species.setCreatedBy("Original creator");
        species.setCreationDateTime(LocalDateTime.of(2026, 1, 1, 10, 0));
        return species;
    }

    private static Plant plant(String name, String speciesId) {
        Plant plant = new Plant();
        plant.setPersonalName(name);
        plant.setPlantSpeciesId(speciesId);
        return plant;
    }

    private static final class Fixture {
        private final FakeActiveSpeciesRepository activeRepository = new FakeActiveSpeciesRepository();
        private final FakeDefaultSpeciesRepository defaultRepository = new FakeDefaultSpeciesRepository();
        private final FakePlantRepository plantRepository = new FakePlantRepository();
        private final PlantSpeciesService catalog = new PlantSpeciesService(defaultRepository, activeRepository);
        private final PlantSpeciesManagementService service = new PlantSpeciesManagementService(
                catalog, defaultRepository, activeRepository, plantRepository,
                new PlantSpeciesValidatorService());
    }

    private static final class FakeDefaultSpeciesRepository implements PlantSpeciesDefaultRepository {
        private final List<PlantSpecies> species = new ArrayList<>();
        @Override public List<PlantSpecies> findAllSpecies() { return List.copyOf(species); }
        @Override public Optional<PlantSpecies> findSpeciesById(String id) {
            return species.stream().filter(item -> item.getSpeciesId().equals(id)).findFirst();
        }
        @Override public List<ApplicationWarning> getWarnings() { return List.of(); }
    }

    private static final class FakeActiveSpeciesRepository implements PlantSpeciesRepository {
        private final Map<String, PlantSpecies> species = new LinkedHashMap<>();
        private int addCalls;
        private int updateCalls;
        private int deleteCalls;
        private int replaceAllCalls;

        private void put(PlantSpecies item) { species.put(item.getSpeciesId(), item); }
        @Override public List<PlantSpecies> findAllSpecies() { return List.copyOf(species.values()); }
        @Override public Optional<PlantSpecies> findSpeciesById(String id) {
            return Optional.ofNullable(species.get(id));
        }
        @Override public List<ApplicationWarning> getWarnings() { return List.of(); }
        @Override public List<ApplicationWarning> addPlantSpecies(PlantSpecies item) {
            addCalls++;
            put(item);
            return List.of();
        }
        @Override public List<ApplicationWarning> updatePlantSpecies(PlantSpecies item) {
            updateCalls++;
            put(item);
            return List.of();
        }
        @Override public List<ApplicationWarning> deletePlantSpecies(PlantSpecies item) {
            deleteCalls++;
            species.remove(item.getSpeciesId());
            return List.of();
        }
        @Override public void replaceAllSpecies(List<PlantSpecies> replacement) {
            replaceAllCalls++;
            species.clear();
            replacement.forEach(this::put);
        }
    }

    private static final class FakePlantRepository implements PlantRepository {
        private final List<Plant> plants = new ArrayList<>();
        @Override public LoadResult<Plant> load() { return new LoadResult<>(List.of(), List.of()); }
        @Override public List<Plant> findAllPlants() { return List.copyOf(plants); }
        @Override public Optional<Plant> findPlantById(String id) { return Optional.empty(); }
        @Override public Plant addPlant(Plant plant) { return plant; }
        @Override public Plant updatePlant(Plant plant, PlantUpdateDeleteInput input) { return plant; }
        @Override public void deletePlant(String plantId) { }
        @Override public Plant updatePlantWateringDate(Plant plant, PlantWateringConfirmationInput input) {
            return plant;
        }
    }
}

