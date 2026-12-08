package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** Keeps one entity type in memory and applies changes only after they are saved successfully. */
final class JsonEntityList<T> {

    private final List<T> items = new ArrayList<>();
    private final JsonFileStore<T> store;
    private final JsonFileLoad<T> loader;
    private final Function<T, String> idOf;

    JsonEntityList(JsonFileStore<T> store, JsonFileLoad<T> loader, Function<T, String> idOf) {
        this.store = store;
        this.loader = loader;
        this.idOf = idOf;
    }

    /** Replaces the in-memory entries with the stored ones and returns all problems found. */
    synchronized List<UserMessage> load() {
        LoadResult<T> result = loader.load();
        items.clear();
        items.addAll(result.items());
        return result.messages();
    }

    /** Adds an entry; it appears in memory only after the file was saved successfully. */
    synchronized List<UserMessage> add(T item) {
        List<T> updated = new ArrayList<>(items);
        updated.add(item);
        return saveAndApply(updated);
    }

    /** Replaces the entry with the same id; memory changes only after a successful save. */
    synchronized List<UserMessage> replace(T item) {
        String id = idOf.apply(item);
        List<T> updated = new ArrayList<>(items);
        updated.replaceAll(existing -> idOf.apply(existing).equals(id) ? item : existing);
        return saveAndApply(updated);
    }

    synchronized List<T> findAll() {
        return List.copyOf(items);
    }

    synchronized Optional<T> findById(String id) {
        return items.stream().filter(item -> idOf.apply(item).equals(id)).findFirst();
    }

    private List<UserMessage> saveAndApply(List<T> updated) {
        List<UserMessage> messages = store.save(updated);
        if (messages.isEmpty()) {
            items.clear();
            items.addAll(updated);
        }
        return messages;
    }
}
