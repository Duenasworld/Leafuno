package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.File;

/** Stores the plants in plant.json (see {@link JsonFileStore} for the save procedure). */
@Repository
public class JsonFileStorePlant extends JsonFileStore<Plant> {
    public JsonFileStorePlant(@Value("${app.user.data-storage-location}") File folder,
                              @Value("${app.user.data-storage-location-archive}") File archiveFolder,
                              ObjectMapper mapper) {
        super(new JsonFileTarget("plant", folder, archiveFolder, mapper),
                OccuredAt.SAVE_STORE_NEW_PLANT_ENTRY);
    }
}