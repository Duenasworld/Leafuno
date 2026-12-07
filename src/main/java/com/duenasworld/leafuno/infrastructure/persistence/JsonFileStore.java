package com.duenasworld.leafuno.infrastructure.persistence;

import com.duenasworld.leafuno.domain.errorHandling.OccuredAt;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.errorHandling.UserMessage;
import tools.jackson.core.JacksonException;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Safely stores a list of domain objects as a JSON file.
 * The new content is written to a .tmp file first, the previous file is kept as .bak,
 * and only then the .tmp file becomes the valid file. A failed save leaves the last
 * valid file untouched.
 * <p>
 * This class does not know any domain classes; plants and locations differ only in
 * file name and context which is hosted in the JsonFileTarget record for common usage.
 *
 * @param <T> type of the stored entries
 */
public class JsonFileStore<T> {

    private static final String SYSTEM_USER = "Systemuser";
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmssSSS");
    private static final FileOp MOVE = new FileOp(UserCode.FILE_MOVE_FAILED_SOURCE_NOT_FOUND,
            UserCode.FILE_MOVE_FAILED_TARGET_IS_PRESENT, UserCode.FILE_MOVE_FAILED);
    private static final FileOp RENAME = new FileOp(UserCode.FILE_RENAME_FAILED_SOURCE_NOT_FOUND,
            UserCode.FILE_RENAME_FAILED_TARGET_IS_PRESENT, UserCode.FILE_RENAME_FAILED);

    private final JsonFileTarget target;
    private final OccuredAt occuredAt;

    protected JsonFileStore(JsonFileTarget target, OccuredAt occuredAt) {
        if (target.archiveFolder() == null) {
            throw new IllegalArgumentException("A store needs an archive folder");
        }
        this.target = target;
        this.occuredAt = occuredAt;
    }

    /**
     * Saves all entries safely. If any step fails, the last valid file stays unchanged.
     *
     * @param items all entries that should be stored (the complete list, not only new ones)
     * @return empty list on success, otherwise the error message of this call
     */
    public synchronized List<UserMessage> save(List<T> items) {
        try {
            ensureDirectory(target.folder());
            File archive = ensureDirectory(target.archiveFolder());

            File json = target.json();
            File bak = target.bak();
            File tmp = target.tmp();

            write(tmp, List.copyOf(items));
            archiveOldBackup(bak, archive);
            replace(json, bak, tmp);
            return List.of();
        } catch (StoreFailure failure) {
            return List.of(new UserMessage(UserMessage.Type.ERROR, failure.code,
                    occuredAt, SYSTEM_USER, failure.getMessage()));
        }
    }

    /** Returns the folder if it exists or could be created, otherwise throws a StoreFailure. */
    private File ensureDirectory(File dir) {
        if (dir.isDirectory()) return dir;
        if (dir.exists()) throw new StoreFailure(UserCode.FOLDER_IS_FILE, "Folder name: " + dir);
        if (dir.mkdirs() || dir.isDirectory()) return dir;
        throw new StoreFailure(reasonForMkdirsFailure(dir), "Folder name: " + dir);
    }

    /** Finds the most likely reason why a folder could not be created. */
    private UserCode reasonForMkdirsFailure(File dir) {
        File parent = dir.getParentFile();
        while (parent != null && !parent.exists()) parent = parent.getParentFile();
        if (parent == null) return UserCode.FOLDER_ERROR_DRIVE_PATH_NOT_VALID;
        if (!parent.canWrite()) return UserCode.FOLDER_ERROR_NO_ACCESS_RIGHTS;
        return UserCode.FOLDER_ERROR_INVALID_SIGNS;
    }

    /** Serializes first and opens the file afterward, so a serialization error never leaves an empty file. */
    private void write(File file, Object data) {
        try {
            String text = target.mapper().writeValueAsString(data);
            try (BufferedWriter writer = new BufferedWriter(
                    new FileWriter(file, StandardCharsets.UTF_8, false))) {
                writer.write(text);
            }
        } catch (IOException | JacksonException e) {
            throw new StoreFailure(UserCode.FILE_SAVE_FAILED, file.getAbsolutePath() + " - " + e.getMessage());
        }
    }

    /** Moves an existing .bak file into the archive folder with a timestamp. */
    private void archiveOldBackup(File bak, File archive) {
        if (!bak.exists()) return;
        File archived = new File(archive,
                target.baseName() + "-" + LocalDateTime.now().format(STAMP) + ".json");
        renameTo(bak, archived, MOVE);
    }

    /** json becomes bak, tmp becomes json. If the second step fails, the old file is restored. */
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

    /** Renames or moves a file and reports each failure reason with its own code. */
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

    /** The three error codes of one kind of file operation. */
    private record FileOp(UserCode sourceMissing, UserCode targetPresent, UserCode failed) { }

    /** Internal signal that one step of a save failed; translated into a UserMessage in save(). */
    private static final class StoreFailure extends RuntimeException {
        private final UserCode code;

        StoreFailure(UserCode code, String detail) {
            super(detail);
            this.code = code;
        }
    }
}