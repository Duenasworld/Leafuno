package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.PlantSpeciesRepository;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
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
 * Non-fatal loading problems are collected as {@link UserMessage} entries so the application can continue.
 * @implNote Requirement traceability: FA-04, FA-09, FA-15, FA-19, NFA-09.
 *
 * @author Patricia Lüthi
 */
@Repository
public class JsonPlantSpeciesDefaultRepository implements PlantSpeciesRepository {
    private final List<PlantSpecies> species;
    private final List<UserMessage> messages;

    /**
     * Loads and validates the catalogue resource when Spring creates this repository.
     * Invalid individual entries are skipped; catalogue-level problems leave the species list empty.
     *
     * @param catalogResourceLocation absolute classpath resource name, for example {@code /data/plant-species-seed.json}
     */
    /** @implNote Requirement traceability: FA-15, FA-19, NFA-09. */
    public JsonPlantSpeciesDefaultRepository(
            @Value("${leafuno.plant-catalog.initial-data}") String catalogResourceLocation,
            ObjectMapper mapper
    ) {
        List<PlantSpecies> loadedSpecies = new ArrayList<>();
        List<UserMessage> loadedMessages = new ArrayList<>();

        try (InputStream input = getClass()
                .getResourceAsStream(catalogResourceLocation)) {

            if (input == null) {
                loadedMessages.add(new UserMessage(
                        UserMessage.Type.ERROR,
                        UserCode.CATALOG_NOT_FOUND,
                        OccuredAt.READ_DEFAULT_CATALOG,
                        "Systemuser"

                ));
            } else {

                JsonNode root = mapper.readTree(input);
                JsonNode speciesNodes = root.path("species");

                if (!speciesNodes.isArray()) {
                    loadedMessages.add(new UserMessage(
                            UserMessage.Type.ERROR,
                            UserCode.CATALOG_STRUCTURE_INVALID,
                            OccuredAt.READ_DEFAULT_CATALOG,
                            "Systemuser"
                    ));
                } else {
                    for (JsonNode speciesNode : speciesNodes) {
                        String speciesId = speciesNode.path("id").asString("unbekannt");

                        try {
                            PlantSpecies plantSpecies =
                                    mapper.treeToValue(speciesNode, PlantSpecies.class);

                            loadedSpecies.add(plantSpecies);
                        } catch (JacksonException e) {
                            loadedMessages.add(new UserMessage(
                                    UserMessage.Type.WARNING,
                                    UserCode.SPECIES_ENTRY_INVALID,
                                    OccuredAt.READ_DEFAULT_CATALOG,
                                    "Systemuser",
                                    speciesId
                            ));
                        }
                    }
                }
            }
        } catch (IOException e) {
            loadedMessages.add(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.CATALOG_READ_FAILED,
                    OccuredAt.READ_DEFAULT_CATALOG,
                    "Systemuser"
            ));
        } catch (JacksonException e) {
            loadedMessages.add(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.CATALOG_JSON_INVALID,
                    OccuredAt.READ_DEFAULT_CATALOG,
                    "Systemuser"
            ));
        }
        this.species = List.copyOf(loadedSpecies);
        this.messages = List.copyOf(loadedMessages);
    }

    /**
     * Returns all successfully loaded species.
     * @implNote Requirement traceability: FA-04, FA-15.
     */
    @Override
    public List<PlantSpecies> findAllSpecies() {
        return species;
    }

    /**
     * Finds a species by its stable catalogue identifier.
     * @implNote Requirement traceability: FA-04, FA-09.
     */
    @Override
    public Optional<PlantSpecies> findSpeciesById(String id) {
        return species.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();
    }

    /**
     * Returns non-fatal messages collected while loading the catalogue.
     * @implNote Requirement traceability: FA-15, FA-19.
     */
    @Override
    public List<UserMessage> getMessages() {
        return messages;
    }

}
