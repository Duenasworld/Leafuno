package com.duenasworld.leafuno.infrastructure.web;

import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.PlantAssesssmentService;
import com.duenasworld.leafuno.application.PlantService;
import com.duenasworld.leafuno.application.PlantSpeciesService;
import com.duenasworld.leafuno.application.StartupService;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.domain.model.AssessmentReason;
import com.duenasworld.leafuno.domain.model.AssessmentResult;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.Suitability;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlantReadControllerTest {

    @Test
    void delegatesAllEndpointsToTheirApplicationServices() {
        PlantService plants = mock(PlantService.class);
        LocationService locations = mock(LocationService.class);
        PlantSpeciesService species = mock(PlantSpeciesService.class);
        PlantAssesssmentService assessments = mock(PlantAssesssmentService.class);
        StartupService startup = mock(StartupService.class);
        PlantReadController controller = new PlantReadController(
                plants, locations, species, assessments, startup);

        Plant plant = new Plant();
        Location location = new Location();
        LocationCreateInput locationInput = new LocationCreateInput(
                "Room", "Desk", LightLevel.BRIGHT, TemperatureLevel.NORMAL, null, "Patricia");
        PlantCreateInput plantInput = new PlantCreateInput(
                "Moni", "monstera", "location-1", null, null, "Patricia");
        LoadAllDataResult startupData = new LoadAllDataResult(List.of(), List.of(), List.of(), List.of());
        AssessmentResult assessment = new AssessmentResult(
                Suitability.SUITABLE, AssessmentReason.LIGHT_LEVEL_MATCH);

        when(startup.loadAllDataAtStart()).thenReturn(startupData);
        when(locations.getAllLocations()).thenReturn(List.of(location));
        when(locations.createLocation(locationInput)).thenReturn(location);
        when(plants.getAllPlants()).thenReturn(List.of(plant));
        when(plants.createPlant(plantInput)).thenReturn(plant);
        when(assessments.getTemperatureRequirementForPlant("p1")).thenReturn(TemperatureLevel.WARM);
        when(assessments.getTemperatureAssessmentForPlant("p1")).thenReturn(assessment);
        when(assessments.getLightRequirementForPlant("p1")).thenReturn(LightLevel.BRIGHT);
        when(assessments.getLightAssessmentForPlant("p1")).thenReturn(assessment);
        when(species.getWarnings()).thenReturn(List.of(new ApplicationWarning(
                com.duenasworld.leafuno.domain.errorHandling.UserCode.CATALOG_NOT_FOUND)));

        assertSame(startupData, controller.status());
        assertEquals(List.of(location), controller.getLocations());
        assertSame(location, controller.addLocation(locationInput));
        assertEquals(List.of(plant), controller.getPlants());
        assertSame(plant, controller.addPlant(plantInput));
        assertEquals("WARM", controller.getTemperatureRequirement("p1"));
        assertSame(assessment, controller.getTemperatureAssessment("p1"));
        assertEquals("BRIGHT", controller.getLightRequirement("p1"));
        assertSame(assessment, controller.getLightAssessment("p1"));
        assertEquals(1, controller.getCatalogWarnings().size());
    }
}
