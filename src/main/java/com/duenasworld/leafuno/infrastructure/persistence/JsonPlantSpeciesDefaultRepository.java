package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.PlantSpeciesRepository;
import com.duenasworld.leafuno.application.dto.ApplicationWarning;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

/**
 * Loads plant species from a configured classpath resource and provides read-only catalogue lookups.
 * Recoverable loading problems are returned as warnings so the application can continue.
 * Invalid individual entries are skipped while valid entries remain available. A missing resource,
 * invalid JSON, unreadable resource, or invalid {@code species} array leaves the catalogue empty
 * and records a warning; this repository does not repair the bundled resource.
 * @implNote Requirement traceability: FA-04, FA-09, FA-15, FA-19, NFA-09.
 *
 * @author Patricia Lüthi
 */
@Repository
public class JsonPlantSpeciesDefaultRepository implements PlantSpeciesRepository {
    private final List<PlantSpecies> species;
    private final List<ApplicationWarning> warnings;

    /**
     * Loads the catalogue resource once when Spring creates this repository.
     * Invalid individual entries are skipped; catalogue-level problems leave the species list empty.
     *
     * @param catalogResourceLocation absolute classpath resource name, for example {@code /data/plant-species-seed.json}
     * @param mapper Jackson mapper used to parse the resource and convert entries
     * @implNote Requirement traceability: FA-15, FA-19, NFA-09.
     */
    public JsonPlantSpeciesDefaultRepository(
            @Value("${leafuno.plant-catalog.initial-data}") String catalogResourceLocation,
            ObjectMapper mapper
    ) {
        List<PlantSpecies> loadedSpecies = new ArrayList<>();
        List<ApplicationWarning> loadedWarnings = new ArrayList<>();

        try (InputStream input = getClass().getResourceAsStream(catalogResourceLocation)) {
            if (input == null) {
                loadedWarnings.add(new ApplicationWarning(UserCode.CATALOG_NOT_FOUND,
                        catalogResourceLocation));
            } else {

                JsonNode root = mapper.readTree(input);
                if (root == null || root.isMissingNode()) {
                    loadedWarnings.add(new ApplicationWarning(UserCode.CATALOG_JSON_INVALID,
                            catalogResourceLocation));
                } else {
                    JsonNode speciesNodes = root.path("species");

                    if (!speciesNodes.isArray()) {
                        loadedWarnings.add(new ApplicationWarning(UserCode.CATALOG_STRUCTURE_INVALID,
                                catalogResourceLocation));
                    } else {
                        for (JsonNode speciesNode : speciesNodes) {
                            String speciesId = speciesNode.path("id").asString("unbekannt");

                            try {
                                PlantSpecies plantSpecies =
                                        mapper.treeToValue(speciesNode, PlantSpecies.class);

                                loadedSpecies.add(plantSpecies);
                            } catch (JacksonException e) {
                                loadedWarnings.add(new ApplicationWarning(UserCode.SPECIES_ENTRY_INVALID,
                                        speciesId));
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            loadedWarnings.add(new ApplicationWarning(UserCode.CATALOG_READ_FAILED,
                    catalogResourceLocation));
        } catch (JacksonException e) {
            loadedWarnings.add(new ApplicationWarning(UserCode.CATALOG_JSON_INVALID,
                    catalogResourceLocation));
        }
        this.species = List.copyOf(loadedSpecies);
        this.warnings = List.copyOf(loadedWarnings);
    }

    /**
     * Returns all successfully loaded species. The returned list is immutable.
     * @return immutable list of valid catalogue entries; empty if none loaded
     * @implNote Requirement traceability: FA-04, FA-15.
     */
    @Override
    public List<PlantSpecies> findAllSpecies() {
        return species;
    }

    /**
     * Finds a species by its stable catalogue identifier.
     * @param id species identifier to search for
     * @return matching species, or empty if no successfully loaded entry has that ID
     * @implNote Requirement traceability: FA-04, FA-09.
     */
    @Override
    public Optional<PlantSpecies> findSpeciesById(String id) {
        return species.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();
    }

    /**
     * Returns non-fatal warnings collected while loading the catalogue.
     * The list is immutable and remains unchanged after construction.
     * @return warnings for missing, unreadable, malformed, or partially invalid catalogue data
     * @implNote Requirement traceability: FA-15, FA-19.
     */
    @Override
    public List<ApplicationWarning> getWarnings() {
        return warnings;
    }

}
