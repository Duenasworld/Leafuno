package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

import java.io.File;
import java.util.ArrayList;
import java.util.List;


/**
 * Reads a JSON array into typed entries and returns recoverable issues alongside valid data.
 * @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-02, NFA-09.
 */
public class JsonFileLoad<T> {

    private static final String SYSTEM_USER = "Systemuser";

    private final JsonFileTarget target;
    private final Class<T> type;
    private final OccuredAt occuredAt;

    /** @implNote Requirement traceability: FA-15, NFA-08. */
    protected JsonFileLoad(JsonFileTarget target, Class<T> type, OccuredAt occuredAt) {
        this.target = target;
        this.type = type;
        this.occuredAt = occuredAt;
    }

    /** Reads all entries. Broken entries are skipped and reported; a missing file is normal on first start.
     * @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-02, NFA-09.
     */
    public synchronized LoadResult<T> load() {
        List<T> items = new ArrayList<>();
        List<UserMessage> problems = new ArrayList<>();
        File json = target.json();

        if (!json.exists()) {
            return new LoadResult<>(items, problems);
        }
        try {
            JsonNode root = target.mapper().readTree(json);          // generic tree
            if (root == null || root.isMissingNode()) {
                problems.add(message(UserMessage.Type.ERROR, UserCode.FILE_LOAD_ERROR,
                        json.getAbsolutePath() + " - empty JSON document"));
                return new LoadResult<>(items, problems);
            }
            if (!root.isArray()) {
                problems.add(message(UserMessage.Type.ERROR, UserCode.FILE_STRUCTURE_INVALID,
                        json.getAbsolutePath()));
                return new LoadResult<>(items, problems);
            }
            for (JsonNode node : root) {
                try {
                    items.add(target.mapper().treeToValue(node, type));   // tree -> object
                } catch (JacksonException e) {
                    problems.add(message(UserMessage.Type.WARNING, UserCode.FILE_ENTRY_INVALID,
                            json.getName() + " - " + e.getMessage()));
                }
            }
        } catch (JacksonException e) {
            problems.add(message(UserMessage.Type.ERROR, UserCode.FILE_LOAD_ERROR,
                    json.getAbsolutePath() + " - " + e.getMessage()));
        }
        return new LoadResult<>(items, problems);
    }

    /** Creates a coded, non-fatal message for the caller.
     * @implNote Requirement traceability: FA-18, FA-19.
     */
    private UserMessage message(UserMessage.Type level, UserCode code, String info) {
        return new UserMessage(level, code, occuredAt, SYSTEM_USER, info);
    }
}
