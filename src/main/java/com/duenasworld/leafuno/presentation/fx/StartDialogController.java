package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.app.UserSettingsFile;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

/**
 * Steuert den Startdialog: fragt beim ersten Start Name und Speicherort ab.
 */
public class StartDialogController {

    // Höchstlänge für den Namen, wird geprüft und in der Fehlermeldung angezeigt.
    private static final int MAX_NAME_LENGTH = 40;

    @FXML
    private TextField userNameField;

    @FXML
    private TextField dataFolderField;

    @FXML
    private Button saveButton;

    private UserSettingsFile settingsFile;
    private boolean saved = false;

    /** Wird von JavaFX automatisch aufgerufen, nachdem das FXML geladen ist. */
    @FXML
    private void initialize() {
        saveButton.setDefaultButton(true);
    }

    /** Übergibt die Einstellungsdatei und füllt den vorgeschlagenen Speicherort ein. */
    public void setSettingsFile(UserSettingsFile settingsFile) {
        this.settingsFile = settingsFile;
        dataFolderField.setText(settingsFile.getDefaultDataFolder().getAbsolutePath());
    }

    /** Öffnet die Ordnerauswahl und übernimmt den gewählten Ordner ins Feld. */
    @FXML
    private void chooseFolder() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle(DisplayTexts.text("ui.start.chooser.title"));

        File start = new File(dataFolderField.getText());
        while (start != null && !start.isDirectory()) {
            start = start.getParentFile();
        }
        if (start != null) {
            chooser.setInitialDirectory(start);
        }

        File chosen = chooser.showDialog(dataFolderField.getScene().getWindow());
        if (chosen != null) {
            if (!chosen.getName().equalsIgnoreCase("Leafuno")) {
                chosen = new File(chosen, "Leafuno");
            }
            dataFolderField.setText(chosen.getAbsolutePath());
        }
    }

    /** Prüft die Eingaben, speichert sie und schliesst den Dialog. */
    @FXML
    private void save() {
        String name = userNameField.getText().trim();
        String folderText = dataFolderField.getText().trim();

        if (name.isBlank()) {
            showError(DisplayTexts.text("ui.start.error.nameMissing"));
            return;
        }
        if (name.length() > MAX_NAME_LENGTH) {
            showError(DisplayTexts.format("ui.start.error.nameTooLong", MAX_NAME_LENGTH));
            return;
        }
        if (folderText.isBlank()) {
            showError(DisplayTexts.text("ui.start.error.folderMissing"));
            return;
        }
        File folder = new File(folderText);
        if (!folder.isAbsolute()) {
            showError(DisplayTexts.text("ui.start.error.pathNotAbsolute"));
            return;
        }
        if (!isUsableFolder(folder)) {
            showError(DisplayTexts.text("ui.start.error.folderNotWritable"));
            return;
        }

        try {
            settingsFile.save(name, folder);
        } catch (IOException exception) {
            System.getLogger(StartDialogController.class.getName())
                    .log(System.Logger.Level.ERROR, "Einstellungen konnten nicht gespeichert werden.", exception);
            showError(DisplayTexts.text("ui.start.error.saveFailed"));
            return;
        }

        saved = true;
        closeWindow();
    }

    /** Legt den Ordner bei Bedarf an und prüft mit einer Testdatei, ob man darin schreiben kann. */
    private boolean isUsableFolder(File folder) {
        if (!folder.isDirectory() && !folder.mkdirs()) {
            return false;
        }
        try {
            File probe = File.createTempFile("write-test", null, folder);
            if (!probe.delete()) {
                probe.deleteOnExit();
            }
            return true;
        } catch (IOException exception) {
            return false;
        }
    }

    /** Schliesst den Dialog, ohne zu speichern. */
    @FXML
    private void cancel() {
        closeWindow();
    }

    /** Zeigt eine verständliche Fehlermeldung an; der Dialog bleibt offen. */
    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    /** Schliesst das Fenster des Dialogs. */
    private void closeWindow() {
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }

    /** Gibt true zurück, wenn gespeichert und nicht abgebrochen wurde. */
    public boolean isSaved() {
        return saved;
    }
}