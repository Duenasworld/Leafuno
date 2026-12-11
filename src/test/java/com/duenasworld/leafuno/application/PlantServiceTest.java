package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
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

    @Test
    void returnsAllPlantsFromRepository() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant expected = plant("plant-1", "Moni");
        repository.plants.add(expected);

        List<Plant> result = new PlantService(repository).getAllPlants();

        assertEquals(List.of(expected), result);
    }

    @Test
    void findsPlantById() {
        FakePlantRepository repository = new FakePlantRepository();
        Plant expected = plant("plant-1", "Moni");
        repository.plants.add(expected);

        Optional<Plant> result = new PlantService(repository).findPlantById("plant-1");

        assertTrue(result.isPresent());
        assertSame(expected, result.orElseThrow());
    }

    @Test
    void returnsEmptyWhenPlantIdDoesNotExist() {
        FakePlantRepository repository = new FakePlantRepository();

        Optional<Plant> result = new PlantService(repository).findPlantById("unknown-plantId");

        assertTrue(result.isEmpty());
    }

    @Test
    void createsPlantAndReturnsRepositoryMessages() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantService service = new PlantService(repository);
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

        CRUDResult<Plant> result = new PlantService(repository).updatePlant(input);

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

        CRUDResult<Plant> result = new PlantService(repository).updatePlant(input);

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

        CRUDResult<Plant> result = new PlantService(repository).deletePlant(input);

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

        CRUDResult<Plant> result = new PlantService(repository).deletePlant(input);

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

        CRUDResult<Plant> result = new PlantService(repository).setNewWateringDate(input);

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

        CRUDResult<Plant> result = new PlantService(repository).setNewWateringDate(input);

        assertEquals(0, repository.wateringDateUpdateCalls);
        assertNull(result.entity());
        assertEquals(1, result.userMessages().size());
        assertEquals(UserCode.PLANT_NOT_FOUND, result.userMessages().getFirst().getErrorCode());
    }

    private static Plant plant(String id, String name) {
        Plant plant = Plant.createNew(name, "monstera_deliciosa", "location-1",
                LocalDate.of(2026, 12, 1), "Note", "Patricia");
        plant.setId(id);
        return plant;
    }

    private static final class FakePlantRepository implements PlantRepository {
        private final List<Plant> plants = new ArrayList<>();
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
