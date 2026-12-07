package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.model.Location;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.File;

/** Loads the saved loactions from location.json (see {@link JsonFileLoad} for the load procedure). */
@Repository
public class JsonFileLoadLocation extends JsonFileLoad<Location> {
    public JsonFileLoadLocation(@Value("${app.user.data-storage-location}") File folder,

                                ObjectMapper mapper) {
        super(new JsonFileTarget("location", folder, mapper), Location.class, OccuredAt.LOAD_LOCATIONS);
    }
}