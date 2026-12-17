package com.duenasworld.leafuno.infrastructure.web;

import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.PlantAssesssmentService;
import com.duenasworld.leafuno.application.PlantService;
import com.duenasworld.leafuno.application.PlantSpeciesService;
import com.duenasworld.leafuno.application.StartupService;
import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
import com.duenasworld.leafuno.domain.model.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlantReadControllerTest {

    private LocationService locations;
    private StartupService startup;
    private PlantReadController controller;

    @BeforeEach
    void setUp() {
        locations = mock(LocationService.class);
        startup = mock(StartupService.class);
        controller = new PlantReadController(
                mock(PlantService.class), locations, mock(PlantSpeciesService.class),
                mock(PlantAssesssmentService.class), startup);
    }

    @Test
    void delegatesStartupDataToStartupService() {
        LoadAllDataResult data = new LoadAllDataResult(List.of(), List.of(), List.of(), List.of());
        when(startup.loadAllDataAtStart()).thenReturn(data);

        assertSame(data, controller.status());
    }

    @Test
    void delegatesLocationsToLocationService() {
        Location location = new Location();
        when(locations.getAllLocations()).thenReturn(List.of(location));

        assertEquals(List.of(location), controller.getLocations());
    }
}
