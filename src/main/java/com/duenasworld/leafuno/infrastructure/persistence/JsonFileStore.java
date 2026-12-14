package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import tools.jackson.core.JacksonException;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Stores a complete list of entries as JSON using a temporary file and backup.
 *
 * <p>The save sequence writes the candidate content to {@code .tmp}, archives an
 * older {@code .bak} if present, moves the current JSON to {@code .bak}, then moves
 * {@code .tmp} into place. If the final move fails, it attempts to restore the
 * previous JSON from {@code .bak}. Any failed step is reported as a
 * {@link StorageException}. This is a rollback strategy; it does not promise an
 * operating-system-level atomic replacement.</p>
 *
 * <p>The store is independent of domain classes. {@link JsonFileTarget} supplies
 * the file paths and mapper.</p>
 *
 * @param <T> type of the stored entries
 * @implNote Requirement traceability: FA-16, FA-19, NFA-02, NFA-08, NFA-09.
 */
public class JsonFileStore<T> {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmssSSS");
    private static final FileOp MOVE = new FileOp(UserCode.FILE_MOVE_ERROR_SOURCE_NOT_FOUND,
            UserCode.FILE_MOVE_ERROR_TARGET_IS_PRESENT, UserCode.FILE_MOVE_ERROR);
    private static final FileOp RENAME = new FileOp(UserCode.FILE_RENAME_ERROR_SOURCE_NOT_FOUND,
            UserCode.FILE_RENAME_ERROR_TARGET_IS_PRESENT, UserCode.FILE_RENAME_ERROR);

    private final JsonFileTarget target;
    /**
     * Creates a store for a target that includes an archive folder.
     *
     * @param target file paths and JSON mapper used for storage
     * @throws IllegalArgumentException if the target has no archive folder
     * @implNote Requirement traceability: FA-16, NFA-02, NFA-08.
     */
    protected JsonFileStore(JsonFileTarget target) {
        if (target.archiveFolder() == null) {
            throw new IllegalArgumentException("A store needs an archive folder");
        }
        this.target = target;
    }

    /**
     * Saves the complete candidate list. A normal return means serialization and
     * replacement completed; a failed step throws and leaves the caller's in-memory
     * collection unchanged.
     *
     * @param items complete list to persist, not just the changed entry
     * @throws StorageException if a directory, serialization, move, or replacement step fails
     * @implNote Requirement traceability: FA-16, FA-19, NFA-02.
     */
    public synchronized void save(List<T> items) {
        try {
            ensureDirectory(target.folder());
            File archive = ensureDirectory(target.archiveFolder());

            File json = target.json();
            File bak = target.bak();
            File tmp = target.tmp();

            write(tmp, List.copyOf(items));
            archiveOldBackup(bak, archive);
            replace(json, bak, tmp);
        } catch (StoreFailure failure) {
            throw new StorageException(failure.code, failure);
        }
    }

    /**
     * Returns the requested directory, creating it when possible.
     *
     * @param dir directory required by the save operation
     * @return the existing or newly created directory
     * @throws StoreFailure if the path is a file or directory creation fails
     * @implNote Requirement traceability: FA-16, NFA-09, FA-19.
     */
    private File ensureDirectory(File dir) {
        if (dir.isDirectory()) return dir;
        if (dir.exists()) throw new StoreFailure(UserCode.FOLDER_IS_FILE, "Folder name: " + dir);
        if (dir.mkdirs() || dir.isDirectory()) return dir;
        throw new StoreFailure(reasonForMkdirsFailure(dir), "Folder name: " + dir);
    }

    /**
     * Infers a user-facing reason code from the nearest existing parent directory.
     * This is a best-effort classification because the filesystem may not expose
     * the exact reason for a failed directory creation.
     *
     * @param dir directory whose creation failed
     * @return most likely path, permission, or invalid-name error code
     * @implNote Requirement traceability: FA-19, NFA-09.
     */
    private UserCode reasonForMkdirsFailure(File dir) {
        File parent = dir.getParentFile();
        while (parent != null && !parent.exists()) parent = parent.getParentFile();
        if (parent == null) return UserCode.FOLDER_ERROR_DRIVE_PATH_NOT_VALID;
        if (!parent.canWrite()) return UserCode.FOLDER_ERROR_NO_ACCESS_RIGHTS;
        return UserCode.FOLDER_ERROR_INVALID_SIGNS;
    }

    /**
     * Serializes the full list before opening the temporary file for writing.
     * A serialization failure therefore cannot truncate the destination file.
     *
     * @param file destination temporary file
     * @param data object graph to serialize
     * @throws StoreFailure if serialization or writing fails
     * @implNote Requirement traceability: FA-16, NFA-02.
     */
    private void write(File file, Object data) {
        try {
            String text = target.mapper().writeValueAsString(data);
            try (BufferedWriter writer = new BufferedWriter(
                    new FileWriter(file, StandardCharsets.UTF_8, false))) {
                writer.write(text);
            }
        } catch (IOException | JacksonException e) {
            throw new StoreFailure(UserCode.FILE_SAVE_ERROR, file.getAbsolutePath() + " - " + e.getMessage());
        }
    }

    /**
     * Moves the previous backup into the archive using a timestamped filename,
     * leaving the standard {@code .bak} path available for the current JSON file.
     *
     * @param bak current backup path
     * @param archive archive directory
     * @implNote Requirement traceability: NFA-02.
     */
    private void archiveOldBackup(File bak, File archive) {
        if (!bak.exists()) return;
        File archived = new File(archive,
                target.baseName() + "-" + LocalDateTime.now().format(STAMP) + ".json");
        renameTo(bak, archived, MOVE);
    }

    /**
     * Replaces the primary file using the prepared temporary file. If moving the
     * temporary file into place fails after the old JSON was moved to {@code .bak},
     * this method attempts to roll the backup back to the primary path.
     *
     * @param json primary JSON path
     * @param bak backup path for the previous primary file
     * @param tmp fully written temporary file
     * @throws StoreFailure if replacement or rollback fails
     * @implNote Requirement traceability: NFA-02, FA-19.
     */
    private void replace(File json, File bak, File tmp) {
        boolean hadJson = json.exists();
        if (hadJson) renameTo(json, bak, RENAME);
        try {
            renameTo(tmp, json, RENAME);
        } catch (StoreFailure failure) {
            if (hadJson && !bak.renameTo(json)) {
                throw new StoreFailure(failure.code, failure.getMessage()
                        + " (rollback failed, last valid data is in " + bak.getName() + ")");
            }
            throw failure;
        }
    }

    /**
     * Moves a file using {@link File#renameTo(File)} after checking source and target.
     * The returned boolean is checked because {@code renameTo} can fail without
     * throwing an exception.
     *
     * @param source file to move
     * @param destination target path
     * @param op error codes for this kind of move
     * @throws StoreFailure if the source is missing, the target exists, or the move fails
     * @implNote Requirement traceability: NFA-02, FA-19.
     */
    private void renameTo(File source, File destination, FileOp op) {
        String detail = "source=" + source.getAbsolutePath() + ", target=" + destination.getAbsolutePath();
        if (!source.exists()) throw new StoreFailure(op.sourceMissing(), detail);
        if (destination.exists()) throw new StoreFailure(op.targetPresent(), detail);
        try {
            if (!source.renameTo(destination)) throw new StoreFailure(op.failed(), detail);
        } catch (SecurityException e) {
            throw new StoreFailure(op.failed(), detail + " - " + e.getMessage());
        }
    }

    /**
     * Groups the error codes used for one kind of file move/rename operation.
     *
     * @implNote Requirement traceability: NFA-02, FA-19.
     */
    /**
     * Error codes for the three ways a file move can fail.
     * @param sourceMissing code used when the source file does not exist
     * @param targetPresent code used when the destination already exists
     * @param failed code used when the move itself fails
     */
    private record FileOp(UserCode sourceMissing, UserCode targetPresent, UserCode failed) { }

    /**
     * Internal signal carrying the error code and technical detail for a failed save step.
     * {@link #save(List)} converts it to the application-facing {@link StorageException}.
     *
     * @implNote Requirement traceability: NFA-02, FA-19.
     */
    private static final class StoreFailure extends RuntimeException {
        private final UserCode code;

        /**
         * @param code user-facing error code for the failed storage step
         * @param detail technical context retained as the exception message
         */
        StoreFailure(UserCode code, String detail) {
            super(detail);
            this.code = code;
        }
    }
}
