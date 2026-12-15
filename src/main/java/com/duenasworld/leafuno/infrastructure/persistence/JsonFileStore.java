package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.StorageException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Stores a complete list of entries as JSON using a temporary file and backup.
 *
 * <p>The save sequence writes and verifies {@code .tmp}, preserves the current JSON
 * as {@code .bak}, then atomically replaces the primary file. The primary is never
 * intentionally removed before the replacement is ready, so a process interruption
 * leaves either the prior or the new complete primary file. If the primary is absent
 * (for example, after an interruption during an older two-step replacement),
 * {@link JsonFileLoad} restores it from the backup. Any failed step is reported as a
 * {@link StorageException}; unsupported atomic moves fail safely.</p>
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

            // Use one immutable snapshot for writing and verification so a caller
            // cannot change the candidate list between these two steps.
            List<T> snapshot = List.copyOf(items);
            write(tmp, snapshot);
            verifyTemporaryFile(tmp, snapshot);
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
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            try (FileChannel channel = FileChannel.open(file.toPath(),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) channel.write(buffer);
                channel.force(true);
            }
        } catch (IOException | JacksonException e) {
            throw new StoreFailure(UserCode.FILE_SAVE_ERROR, file.getAbsolutePath() + " - " + e.getMessage());
        }
    }

    /**
     * Reads the bytes back from the temporary file before the current primary file is touched.
     * Checks the top-level array, item count, and whether every saved item can be deserialized
     * to the corresponding item's runtime type.
     *
     * @param file completed temporary JSON file
     * @param expected items supplied to {@link #save(List)}
     * @throws StoreFailure if the written candidate cannot be read back as the expected list
     * @implNote Requirement traceability: NFA-02.
     */
    private void verifyTemporaryFile(File file, List<T> expected) {
        try {
            JsonNode root = target.mapper().readTree(file);
            if (root == null || !root.isArray() || root.size() != expected.size()) {
                throw new StoreFailure(UserCode.FILE_SAVE_ERROR,
                        "Temporary JSON has an invalid array structure: " + file.getAbsolutePath());
            }

            for (int i = 0; i < expected.size(); i++) {
                T item = expected.get(i);
                // List.copyOf in save() guarantees that candidate items are non-null.
                target.mapper().treeToValue(root.get(i), item.getClass());
            }
        } catch (JacksonException e) {
            throw new StoreFailure(UserCode.FILE_SAVE_ERROR,
                    "Temporary JSON could not be verified: " + file.getAbsolutePath() + " - " + e.getMessage());
        }
    }

    /**
     * Moves the previous backup into the archive using a unique timestamped filename,
     * leaving the standard {@code .bak} path available for a copy of the current JSON file.
     *
     * @param bak current backup path
     * @param archive archive directory
     * @implNote Requirement traceability: NFA-02.
     */
    private void archiveOldBackup(File bak, File archive) {
        if (!bak.exists()) return;
        File archived = nextArchiveFile(archive);
        moveAtomically(bak, archived, false, MOVE);
    }

    /** Finds a timestamped archive name that does not replace an earlier backup. */
    private File nextArchiveFile(File archive) {
        String stamp = LocalDateTime.now().format(STAMP);
        File candidate = new File(archive, target.baseName() + "-" + stamp + ".json");
        int sequence = 1;
        while (candidate.exists()) {
            candidate = new File(archive, target.baseName() + "-" + stamp + "-" + sequence++ + ".json");
        }
        return candidate;
    }

    /**
     * Copies the current primary to a prepared backup, then atomically replaces the primary
     * with the verified temporary file. The current primary remains in place until replacement.
     *
     * @param json primary JSON path
     * @param bak backup path for the previous primary file
     * @param tmp fully written temporary file
     * @throws StoreFailure if backup preparation or atomic replacement fails
     * @implNote Requirement traceability: NFA-02, FA-19.
     */
    private void replace(File json, File bak, File tmp) {
        if (json.exists()) {
            File backupTmp = target.backupTmp();
            try {
                Files.copy(json.toPath(), backupTmp.toPath(), StandardCopyOption.REPLACE_EXISTING);
                forceFile(backupTmp);
                if (Files.mismatch(json.toPath(), backupTmp.toPath()) != -1) {
                    throw new StoreFailure(UserCode.FILE_SAVE_ERROR,
                            "Backup verification failed: " + backupTmp.getAbsolutePath());
                }
                moveAtomically(backupTmp, bak, true, RENAME);
            } catch (IOException e) {
                throw new StoreFailure(UserCode.FILE_SAVE_ERROR,
                        "Could not prepare backup " + bak.getAbsolutePath() + " - " + e.getMessage());
            }
        }

        try {
            moveAtomically(tmp, json, true, RENAME);
        } catch (StoreFailure failure) {
            if (!json.exists() && bak.exists()) {
                try {
                    moveAtomically(bak, json, false, RENAME);
                } catch (StoreFailure recoveryFailure) {
                    throw new StoreFailure(failure.code, failure.getMessage()
                            + " (recovery failed; last valid data remains in " + bak.getName() + ")");
                }
            }
            throw failure;
        }
    }

    /** Forces a copied backup file's contents to the storage device before primary replacement. */
    private void forceFile(File file) throws IOException {
        try (FileChannel channel = FileChannel.open(file.toPath(), StandardOpenOption.WRITE)) {
            channel.force(true);
        }
    }

    /**
     * Moves a file atomically after checking source and destination. It does not fall back
     * to a non-atomic move: callers receive an error while the previous primary is still intact.
     *
     * @param source file to move
     * @param destination target path
     * @param replaceExisting whether an existing destination may be replaced
     * @param op error codes for this kind of move
     * @throws StoreFailure if the source is missing, the target exists, or the move fails
     * @implNote Requirement traceability: NFA-02, FA-19.
     */
    private void moveAtomically(File source, File destination, boolean replaceExisting, FileOp op) {
        String detail = "source=" + source.getAbsolutePath() + ", target=" + destination.getAbsolutePath();
        if (!source.exists()) throw new StoreFailure(op.sourceMissing(), detail);
        if (!replaceExisting && destination.exists()) throw new StoreFailure(op.targetPresent(), detail);
        try {
            if (replaceExisting) {
                Files.move(source.toPath(), destination.toPath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.move(source.toPath(), destination.toPath(), StandardCopyOption.ATOMIC_MOVE);
            }
        } catch (AtomicMoveNotSupportedException e) {
            throw new StoreFailure(op.failed(), detail + " - atomic move is not supported");
        } catch (IOException | SecurityException e) {
            throw new StoreFailure(op.failed(), detail + " - " + e.getMessage());
        } catch (UnsupportedOperationException e) {
            throw new StoreFailure(op.failed(), detail + " - atomic move is not supported");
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
