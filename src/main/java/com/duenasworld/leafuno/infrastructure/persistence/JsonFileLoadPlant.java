package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.model.Plant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.File;

/** Loads the svaed plants from  plant.json (see {@link JsonFileLoad} for the load procedure). */
@Repository
public class JsonFileLoadPlant extends JsonFileLoad<Plant> {
    public JsonFileLoadPlant(@Value("${app.user.data-storage-location}") File folder,
                             ObjectMapper mapper) {
        super(new JsonFileTarget("plant", folder, mapper), Plant.class, OccuredAt.LOAD_PLANTS);
    }
}