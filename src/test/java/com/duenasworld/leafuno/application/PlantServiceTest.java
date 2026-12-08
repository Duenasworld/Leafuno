package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.application.dto.PlantCRUDResult;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.Plant;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Tests that plant creation maps input data and delegates persistence to the repository. */
class PlantServiceTest {

    @Test
    void createsPlantAndReturnsRepositoryMessages() {
        FakePlantRepository repository = new FakePlantRepository();
        PlantService service = new PlantService(repository);
        PlantCreateInput input = new PlantCreateInput(
                "Moni", "monstera_deliciosa", "location-1", LocalDate.of(2026, 12, 1),
                "Near the window", "Patricia");

        PlantCRUDResult result = service.createPlant(input);

        assertNotNull(result.plant().getId());
        assertEquals("Moni", result.plant().getPersonalName());
        assertEquals("monstera_deliciosa", result.plant().getPlantSpeciesId());
        assertEquals("location-1", result.plant().getLocationId());
        assertEquals(input.lastWateredDate(), result.plant().getLastWateredDate());
        assertEquals("Near the window", result.plant().getPlantNotes());
        assertEquals(List.of(result.plant()), repository.plants);
        assertEquals(List.of(), result.userMessages());
    }

    private static final class FakePlantRepository implements PlantRepository {
        private final List<Plant> plants = new ArrayList<>();
        @Override public List<UserMessage> load() { return List.of(); }
        @Override public List<Plant> findAllPlants() { return List.copyOf(plants); }
        @Override public Optional<Plant> findPlantById(String id) {
            return plants.stream().filter(plant -> plant.getId().equals(id)).findFirst();
        }
        @Override public List<UserMessage> addPlant(Plant plant) {
            plants.add(plant);
            return List.of();
        }
    }
}
