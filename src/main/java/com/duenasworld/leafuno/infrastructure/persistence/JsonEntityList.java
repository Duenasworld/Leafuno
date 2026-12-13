package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.LoadResult;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Keeps one entity type in memory and applies changes only after they are saved successfully.
 * @implNote Requirement traceability: FA-15, FA-16, NFA-02, NFA-03.
 */
final class JsonEntityList<T> {

    private final List<T> items = new ArrayList<>();
    private final JsonFileStore<T> store;
    private final JsonFileLoad<T> loader;
    private final Function<T, String> idOf;
    private final Function<T, ?> keyOf;

    JsonEntityList(JsonFileStore<T> store, JsonFileLoad<T> loader,
                   Function<T, String> idOf, Function<T, ?> keyOf) {
        this.store = store;
        this.loader = loader;
        this.idOf = idOf;
        this.keyOf = keyOf;
    }

    /** Replaces the in-memory entries with the stored ones and returns all problems found.
     * @implNote Requirement traceability: FA-15, FA-18, FA-19, NFA-03.
     */
    synchronized List<UserMessage> load() {
        LoadResult<T> result = loader.load();
        items.clear();
        items.addAll(result.items());
        return result.messages();
    }

    /** Adds an entry; it appears in memory only after the file was saved successfully.
     * @implNote Requirement traceability: FA-01, FA-04, FA-16, NFA-02, NFA-03.
     */
    synchronized ChangeResult add(T item) {
        Object key = keyOf.apply(item);

        // Reject entries whose normalized key is already present.
        if (items.stream().anyMatch(existing -> keyOf.apply(existing).equals(key))) {
            return ChangeResult.duplicate();
        }
        List<T> updated = new ArrayList<>(items);
        updated.add(item);
        return saveAndApply(updated);
    }

    /** Replaces the entry with the same identifier; memory changes only after a successful save.
     * @implNote Requirement traceability: FA-02, FA-05, FA-11, FA-16, NFA-02, NFA-03.
     */
    synchronized ChangeResult replace(T item) {
        String id = idOf.apply(item);

        // If the given item is not found in the current list, no update will take place
        if (items.stream().noneMatch(existing -> idOf.apply(existing).equals(id))) {
            return ChangeResult.notFound();
        }

        Object key = keyOf.apply(item);
        if (items.stream().anyMatch(existing ->
                !idOf.apply(existing).equals(id) && Objects.equals(keyOf.apply(existing), key))) {
            return ChangeResult.duplicate();
        }

        // updated item is found
        List<T> updated = new ArrayList<>(items);
        updated.replaceAll(existing -> idOf.apply(existing).equals(id) ? item : existing);
        return saveAndApply(updated);
    }

    /** Deletes the entry with the same identifier; memory changes only after a successful save.
     * @implNote Requirement traceability: FA-03, FA-06, FA-16, NFA-02, NFA-03.
     */
    synchronized ChangeResult delete(T item) {
        String id = idOf.apply(item);

        // Create a replacement list without the requested entry.
        List<T> remaining = items.stream()
                .filter(existing -> !idOf.apply(existing).equals(id))
                .toList();

        // Equal sizes mean that no item with the requested plantId was present.
        if (remaining.size() == items.size()) {
            return ChangeResult.notFound();
        }

        // Save the replacement list and update memory only after the save succeeds.
        return saveAndApply(remaining);
    }

    /** Returns an immutable snapshot of the current entries.
     * @implNote Requirement traceability: FA-07, FA-12, FA-13, NFA-03.
     */
    synchronized List<T> findAll() {
        return List.copyOf(items);
    }

    /** Looks up one current entry by identifier.
     * @implNote Requirement traceability: FA-02, FA-03, FA-05, FA-06, FA-11.
     */
    synchronized Optional<T> findById(String id) {
        return items.stream().filter(item -> idOf.apply(item).equals(id)).findFirst();
    }

    /** Persists a candidate list before replacing the visible in-memory state.
     * @implNote Requirement traceability: FA-16, NFA-02, NFA-03, FA-19.
     */
    private ChangeResult saveAndApply(List<T> updated) {
        List<UserMessage> messages = store.save(updated);
        if (!messages.isEmpty()) {
            return ChangeResult.saveFailed(messages);
        }
        items.clear();
        items.addAll(updated);
        return ChangeResult.done();
    }
}
