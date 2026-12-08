package com.duenasworld.leafuno.application;

import com.duenasworld.leafuno.application.dto.LocationCRUDResult;
import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Tests that location creation maps input data and delegates persistence to the repository. */
class LocationServiceTest {

    @Test
    void createsLocationAndReturnsRepositoryMessages() {
        FakeLocationRepository repository = new FakeLocationRepository();
        LocationService service = new LocationService(repository);
        LocationCreateInput input = new LocationCreateInput(
                "Living room", "Window", LightLevel.BRIGHT, TemperatureLevel.NORMAL,
                "Indirect daylight", "Patricia");

        LocationCRUDResult result = service.createLocation(input);

        assertNotNull(result.location().getId());
        assertEquals("Living room", result.location().getRoomName());
        assertEquals("Window", result.location().getSpotName());
        assertEquals(LightLevel.BRIGHT, result.location().getLightLevel());
        assertEquals(TemperatureLevel.NORMAL, result.location().getTemperatureLevel());
        assertEquals("Indirect daylight", result.location().getLocationNotes());
        assertEquals(List.of(result.location()), repository.locations);
        assertEquals(List.of(), result.userMessages());
    }

    private static final class FakeLocationRepository implements LocationRepository {
        private final List<Location> locations = new ArrayList<>();
        @Override public List<UserMessage> load() { return List.of(); }
        @Override public List<Location> findAllLocations() { return List.copyOf(locations); }
        @Override public Optional<Location> findLocationById(String id) {
            return locations.stream().filter(location -> location.getId().equals(id)).findFirst();
        }
        @Override public List<UserMessage> addLocation(Location location) {
            locations.add(location);
            return List.of();
        }
    }
}
