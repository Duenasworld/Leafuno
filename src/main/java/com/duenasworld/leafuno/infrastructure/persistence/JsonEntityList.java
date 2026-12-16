package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.application.dto.LoadResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Keeps the current entries of one entity type in memory and persists each change as a full list.
 *
 * <p>Mutations build a candidate list and save it before changing {@code items}. If saving fails,
 * the in-memory list therefore remains at its previous state. Synchronized methods protect this
 * list's operations from overlapping within this instance; they do not coordinate separate
 * repository instances or make several entity lists one shared transaction.</p>
 * @implNote Requirement traceability: FA-15, FA-16, SFA-01, NFA-02, NFA-03.
 */
final class JsonEntityList<T> {

    private final List<T> items = new ArrayList<>();
    private final JsonFileStore<T> store;
    private final JsonFileLoad<T> loader;

    /** Extracts an entity's stable ID, used to find, replace, and delete that same record. */
    private final Function<T, String> idOf;

    /** Extracts the value used to detect duplicates; this can be a composite or normalized key. */
    private final Function<T, ?> keyOf;

    /**
     * Creates a collection with the file operations and the two entity-to-value functions it needs.
     * For example, repositories pass {@code Plant::getId} as {@code idOf} and
     * {@code PlantKey::of} as {@code keyOf}. The first identifies a record; the second
     * defines when two records count as duplicates.
     *
     * @param store persists a complete candidate list
     * @param loader reads the initial list and any recoverable warnings
     * @param idOf function that returns an entity's ID for lookup, update, and deletion
     * @param keyOf function that returns its uniqueness key for add/update duplicate checks
     */
    JsonEntityList(JsonFileStore<T> store, JsonFileLoad<T> loader,
                   Function<T, String> idOf, Function<T, ?> keyOf) {
        this.store = store;
        this.loader = loader;
        this.idOf = idOf;
        this.keyOf = keyOf;
    }

    /** Loads entries and warnings, then replaces the current in-memory list with the loaded entries.
     * A storage exception leaves the current list unchanged because replacement happens after loading.
     * @return loaded entries and any recoverable warnings
     * @implNote Requirement traceability: FA-15, FA-18, FA-19, SFA-01, NFA-03.
     */
    synchronized LoadResult<T> load() {
        LoadResult<T> result = loader.load();
        items.clear();
        items.addAll(result.items());
        return result;
    }

    /** Adds an entry unless its comparison key already exists.
     * The candidate list is persisted before it becomes the in-memory state.
     * @param item entity to add
     * @return result indicating success or a duplicate key
     * @implNote Requirement traceability: FA-01, FA-04, SFA-01, NFA-02, NFA-03.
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

    /** Replaces an existing entry by ID, rejecting a comparison key already used by another entry.
     * The candidate list is persisted before it becomes the in-memory state.
     * @param item replacement entity; its ID selects the existing entry
     * @return result indicating success, duplicate key, or missing ID
     * @implNote Requirement traceability: FA-02, FA-05, FA-11, SFA-01, NFA-02, NFA-03.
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

    /**
     * Replaces the entire collection, persisting the candidate list before applying it in memory.
     * Used when a catalogue is initialized from its bundled defaults or explicitly reset.
     *
     * @param replacement complete replacement collection
     * @implNote Requirement traceability: NFA-02; used for species-catalogue initialization and reset.
     */
    synchronized void replaceAll(List<T> replacement) {
        List<T> candidate = List.copyOf(replacement);
        store.save(candidate);
        items.clear();
        items.addAll(candidate);
    }

    /** Deletes an entry by ID. The candidate list is persisted before it becomes the in-memory state.
     * @param item entity whose ID selects the entry to delete
     * @return whether deletion was saved or no entry with that ID existed
     * @implNote Requirement traceability: FA-03, FA-06, SFA-01, NFA-02, NFA-03.
     */
    synchronized ChangeResult delete(T item) {
        String id = idOf.apply(item);

        // Create a replacement list without the requested entry.
        List<T> remaining = items.stream()
                .filter(existing -> !idOf.apply(existing).equals(id))
                .toList();

        // Equal sizes mean that no item with the requested ID was present.
        if (remaining.size() == items.size()) {
            return ChangeResult.notFound();
        }

        // Save the replacement list and update memory only after the save succeeds.
        return saveAndApply(remaining);
    }

    /** Returns an immutable snapshot of the current list; contained entity objects are not deep-copied.
     * @return unmodifiable list snapshot
     * @implNote Requirement traceability: FA-07, FA-12, FA-13, NFA-03.
     */
    synchronized List<T> findAll() {
        return List.copyOf(items);
    }

    /** Looks up one current entry by identifier.
     * @param id identifier to find
     * @return the first matching entry, or empty if no current entry has that ID
     * @implNote Requirement traceability: FA-02, FA-03, FA-05, FA-06, FA-11, SFA-01.
     */
    synchronized Optional<T> findById(String id) {
        return items.stream().filter(item -> idOf.apply(item).equals(id)).findFirst();
    }

    /** Persists a candidate list before replacing the visible in-memory state.
     * A thrown storage exception exits before either {@code clear()} or {@code addAll()} runs.
     * @param updated complete replacement list
     * @return successful change result
     * @implNote Requirement traceability: FA-16, SFA-01, NFA-02, NFA-03.
     */
    private ChangeResult saveAndApply(List<T> updated) {
        store.save(updated);
        items.clear();
        items.addAll(updated);
        return ChangeResult.done();
    }
}
