package com.duenasworld.leafuno.application.dto;

import com.duenasworld.leafuno.domain.model.*;

import java.util.List;

/**
 * Contains the values submitted to update or delete a plant species from an application request.
 *
 * @implNote Requirement traceability: SFA-01.
 */

public record PlantSpeciesUpdateDeleteInput(

        String plantSpeciesId,
        String name,
        String botanicalName,
        List<PlantSpeciesSynonyms> synonyms,
        String family,
        LightLevel lightLevel,
        TemperatureLevel temperatureLevel,
        HumidityLevel humidityLevel,
        Integer baseIntervalDays,
        String idealLocationDetail,
        String preferredTemperatureRange,
        String wateringIntervalPractice,
        String wateringCheckAlternative,
        String description,
        String careNote,
        String userName,
        List<PlantSpeciesSource> sources


) {
}
