package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.core.JacksonException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

/**
 * Dies ist die Schicht, die den Artenkatalog aus der JSON-Datei lädt und Suchanfragen dazu beantwortet.
 * Diese Klasse kennt den Speicherort der JSON-Datei.
 */
@Repository
public class JsonPlantRepository {
    private final List<PlantSpecies> species;
    private final List<UserMessage> messages;
    private List<PlantSpecies> speciesTemp;
    /**
     * The constructor is loading at start of spring the default plant repository from the JSON-file
     */
    public JsonPlantRepository() {
        List<PlantSpecies> loadedSpecies = new ArrayList<>();
        List<UserMessage> loadedMessages = new ArrayList<>();
        try {

            try (InputStream input = getClass()
                    .getResourceAsStream("/data/plant-species-seed.json")) {

                if (input == null) {
                    loadedMessages.add(new UserMessage(
                            UserMessage.Type.ERROR,
                            UserCode.CATALOG_NOT_FOUND
                    ));
                } else {

                    ObjectMapper mapper = new ObjectMapper();

                    /** reads record for record and in case something is wrong with a single entry, not the whole
                     * reading of the catalogue fails
                     */
                    JsonNode root = mapper.readTree(input);
                    JsonNode speciesNodes = root.path("species");

                    if (!speciesNodes.isArray()) {
                        loadedMessages.add(new UserMessage(
                                UserMessage.Type.ERROR,
                                UserCode.CATALOG_STRUCTURE_INVALID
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
                                        speciesId
                                ));
                            }
                        }
                    }
                }
            } catch (IOException e) {
                loadedMessages.add(new UserMessage(
                        UserMessage.Type.ERROR,
                        UserCode.CATALOG_READ_FAILED
                ));
            }
        }
        catch (JacksonException e) {
            loadedMessages.add(new UserMessage(
                    UserMessage.Type.ERROR,
                    UserCode.CATALOG_JSON_INVALID
            ));
        }
        this.species = List.copyOf(loadedSpecies);
        this.messages = List.copyOf(loadedMessages);
    }

    public List<PlantSpecies> findAllSpecies() {
        return species;
    }

    public Optional<PlantSpecies> findSpeciesById(String id) {
        return species.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();
    }

    public List<UserMessage> getMessages() {
        return messages;
    }

}