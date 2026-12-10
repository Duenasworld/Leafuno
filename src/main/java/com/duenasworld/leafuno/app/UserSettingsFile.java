package com.duenasworld.leafuno.app;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Properties;


/**
 * Liest und schreibt die persönliche Einstellungsdatei
 * application-user.properties im Ordner "Leafuno" des Benutzerordners.
 */


public class UserSettingsFile {

    private final File userHome;
    private final File appFolder;
    private final File file;

    /**
     * Für die App: verwendet den Benutzerordner des aktuellen Computers.
     */
    public UserSettingsFile() {
        this(new File(System.getProperty("user.home")));
    }

    /**
     * Für Tests: erlaubt einen eigenen (temporären) Benutzerordner.
     */
    UserSettingsFile(File userHome) {

        this.userHome = userHome;
        this.appFolder = new File(userHome, "Leafuno");
        this.file = new File(appFolder, "application-user.properties");
    }

    /**
     * Gibt true zurück, wenn die Einstellungen schon gespeichert wurden.
     */
    public boolean exists() {
        return file.isFile();
    }


    /**
     * Vorschlag für den Speicherort im Startdialog.
     */
    public File getDefaultDataFolder() {
        return appFolder;
    }

    /**
     * Prüft, ob der gewählte Ordner im Benutzerbereich liegt (NFA-09).
     */
    public boolean isInUserHome(File folder) {
        Path home = userHome.toPath().toAbsolutePath().normalize();
        Path chosen = folder.toPath().toAbsolutePath().normalize();
        return chosen.startsWith(home);
    }

    /**
     * Schreibt Name und Speicherort in die Einstellungsdatei.
     */
    public void save(String userName, File dataFolder) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("app.user.name", userName);
        properties.setProperty("app.user.data-storage-location", dataFolder.getAbsolutePath());
        properties.setProperty("app.user.data-storage-location-archive", new File(dataFolder, "Archive").getAbsolutePath());

        if (!appFolder.isDirectory() && !appFolder.mkdirs()) {
            throw new IOException("Ordner konnte nicht erstellt werden: " + appFolder);
        }
        try (FileOutputStream out = new FileOutputStream(file)) {
            properties.store(out, "Leafuno-persoenliche Einstellungen");

        }
    }
}

