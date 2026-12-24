package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.domain.model.PlantSpecies;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import com.duenasworld.leafuno.domain.model.PlantSpeciesSynonyms;
import com.duenasworld.leafuno.domain.model.PlantSpeciesSource;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.StringJoiner;

import com.duenasworld.leafuno.application.PlantSpeciesService;

/**
 * Steuert das Artenkatalog-Fenster.
 * Zeigt die verfügbaren Pflanzenarten
 * und deren Detailinformationen an.
 */
public class SpeciesCatalogController {

    // Service für den Zugriff auf die Pflanzenarten
    private PlantSpeciesService plantSpeciesService;

    // Liste aller Pflanzenarten
    @FXML
    private ListView<PlantSpecies> speciesListView;

    // Button zum Zurücksetzen des Artenkatalogs
    @FXML
    private Button resetSpeciesCatalogButton;

    // Name der Pflanzenart
    @FXML
    private Label speciesNameLabel;

    // Botanischer Name
    @FXML
    private Label botanicalNameLabel;

    // Pflanzenfamilie
    @FXML
    private Label familyLabel;

    // Synonyme
    @FXML
    private Label synonymsLabel;

    // Lichtbedarf
    @FXML
    private Label lightLevelLabel;

    // Temperaturbedarf
    @FXML
    private Label temperatureLevelLabel;

    // Idealer Standort
    @FXML
    private Label idealLocationLabel;

    // Bevorzugter Temperaturbereich
    @FXML
    private Label temperatureRangeLabel;

    // Giessintervall
    @FXML
    private Label wateringIntervalLabel;

    // Praktische Giesshinweise
    @FXML
    private Label wateringPracticeLabel;

    // Prüfung vor dem Giessen
    @FXML
    private Label wateringCheckLabel;

    // Pflegehinweise
    @FXML
    private Label careNoteLabel;

    // Quellen
    @FXML
    private Label sourcesLabel;

    /**
     * Initialisiert die grafischen Elemente,
     * nachdem die FXML-Datei geladen wurde.
     */
    @FXML
    private void initialize() {

        // Bestimmt die Darstellung einer einzelnen Pflanzenart
        speciesListView.setCellFactory(list -> new ListCell<>() {

            @Override
            protected void updateItem(PlantSpecies species, boolean empty) {

                super.updateItem(species, empty);

                // Leere Listenzellen zurücksetzen
                if (empty || species == null) {
                    setText(null);
                } else {

                    // Pflanzenname und botanischen Namen
                    // untereinander anzeigen
                    setText(species.getName()
                            + "\n" + species.getBotanicalName());
                }
            }
        });

        // Reagiert auf die Auswahl einer Pflanzenart
        speciesListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldSpecies, newSpecies) -> {

                    showSpeciesDetails(newSpecies);

                });
    }

    /**
     * Übergibt den bestehenden Service an den Controller.
     */
    public void setServices(PlantSpeciesService plantSpeciesService) {

        this.plantSpeciesService = plantSpeciesService;

        // Pflanzenarten laden
        refreshSpeciesList();
    }

    /**
     * Lädt alle Pflanzenarten aus dem bestehenden Service
     * und aktualisiert die Liste im Artenkatalog.
     */
    private void refreshSpeciesList() {

        speciesListView.getItems().setAll(
                plantSpeciesService.getAllSpecies()
        );
    }

    /**
     * Zeigt die Detailinformationen der ausgewählten Pflanzenart.
     */
    private void showSpeciesDetails(PlantSpecies species) {

        // Keine Pflanzenart ausgewählt
        if (species == null) {
            clearSpeciesDetails();
            return;
        }

        // Allgemeine Informationen
        speciesNameLabel.setText(species.getName());

        botanicalNameLabel.setText(species.getBotanicalName());

        familyLabel.setText(
                DisplayTexts.format("ui.catalog.label.family",
                        species.getFamily())
        );

        // Standortansprüche
        lightLevelLabel.setText(
                DisplayTexts.format("ui.catalog.label.light",
                        species.getLightLevel() == null
                                ? "–"
                                : DisplayTexts.text("lightLevel",
                                species.getLightLevel()))
        );

        temperatureLevelLabel.setText(
                DisplayTexts.format("ui.catalog.label.temperature",
                        species.getTemperatureLevel() == null
                                ? "–"
                                : DisplayTexts.text("temperatureLevel",
                                species.getTemperatureLevel()))
        );

        idealLocationLabel.setText(
                DisplayTexts.format("ui.catalog.label.location",
                        species.getIdealLocationDetail())
        );

        temperatureRangeLabel.setText(
                DisplayTexts.format("ui.catalog.label.temperatureRange",
                        species.getPreferredTemperatureRange())
        );

        // Informationen zum Giessen
        wateringIntervalLabel.setText(
                species.getBaseIntervalDays() == null
                        ? ""
                        : DisplayTexts.format("ui.catalog.label.interval",
                        species.getBaseIntervalDays())
        );

        wateringPracticeLabel.setText(
                DisplayTexts.format("ui.catalog.label.practice",
                        species.getWateringIntervalPractice())
        );

        wateringCheckLabel.setText(
                DisplayTexts.format("ui.catalog.label.check",
                        species.getWateringCheckAlternative())
        );

        // Pflegehinweise
        careNoteLabel.setText(
                DisplayTexts.format("ui.catalog.label.care",
                        species.getCareNote())
        );

        // Synonyme und Quellen
        synonymsLabel.setText(formatSynonyms(species));
        sourcesLabel.setText(formatSources(species));
    }

    /**
     * Entfernt die Informationen der vorherigen Auswahl.
     */
    private void clearSpeciesDetails() {

        speciesNameLabel.setText(
                DisplayTexts.text("ui.catalog.hint.choose")
        );

        botanicalNameLabel.setText("");
        familyLabel.setText("");
        synonymsLabel.setText("");
        lightLevelLabel.setText("");
        temperatureLevelLabel.setText("");
        idealLocationLabel.setText("");
        temperatureRangeLabel.setText("");
        wateringIntervalLabel.setText("");
        wateringPracticeLabel.setText("");
        wateringCheckLabel.setText("");
        careNoteLabel.setText("");
        sourcesLabel.setText("");
    }

    /**
     * Fasst die Synonyme einer Pflanzenart zusammen.
     */
    private String formatSynonyms(PlantSpecies species) {

        if (species.getSynonyms() == null) {
            return "";
        }

        StringJoiner names = new StringJoiner(", ");

        for (PlantSpeciesSynonyms synonym : species.getSynonyms()) {

            if (synonym != null
                    && synonym.getName() != null
                    && !synonym.getName().isBlank()) {

                names.add(synonym.getName());
            }
        }

        if (names.length() == 0) {
            return "";
        }

        return DisplayTexts.format("ui.catalog.label.synonyms",
                names.toString());
    }

    /**
     * Zeigt die Quellen einer Pflanzenart untereinander an.
     */
    private String formatSources(PlantSpecies species) {

        if (species.getSources() == null) {
            return "";
        }

        StringJoiner sources = new StringJoiner("\n");

        for (PlantSpeciesSource source : species.getSources()) {

            if (source == null) {
                continue;
            }

            String name = source.getName();
            String url = source.getUrl();

            if (name != null && !name.isBlank()) {

                if (url != null && !url.isBlank()) {
                    sources.add(name + " – " + url);
                } else {
                    sources.add(name);
                }

            } else if (url != null && !url.isBlank()) {
                sources.add(url);
            }
        }

        if (sources.length() == 0) {
            return "";
        }

        return DisplayTexts.format("ui.catalog.label.sources",
                sources.toString());
    }
    /**
     * Setzt den Artenkatalog nach einer Bestätigung
     * auf den mitgelieferten Standardkatalog zurück.
     */
    @FXML
    private void resetSpeciesCatalog() {

        // Bestätigungsdialog erstellen
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                DisplayTexts.text("catalog.reset.confirm"),
                ButtonType.OK,
                ButtonType.CANCEL
        );

        confirmation.setTitle(
                DisplayTexts.text("catalog.reset.title")
        );

        confirmation.setHeaderText(null);

        // Dialoggrösse an längere Meldungstexte anpassen
        confirmation.getDialogPane().setPrefWidth(520);

        confirmation.getDialogPane().setMinHeight(
                javafx.scene.layout.Region.USE_PREF_SIZE
        );

        // Bei Abbrechen die Methode verlassen
        if (confirmation.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {

            // Bestehenden Backend-Service aufrufen
            plantSpeciesService.resetToDefaultCatalog();

            // Alte Auswahl entfernen
            speciesListView.getSelectionModel().clearSelection();

            // Liste aktualisieren
            refreshSpeciesList();

            // Detailinformationen zurücksetzen
            clearSpeciesDetails();

            // Erfolgsmeldung anzeigen
            new Alert(
                    Alert.AlertType.INFORMATION,
                    DisplayTexts.text("catalog.reset.completed")
            ).showAndWait();

        } catch (RuntimeException failure) {

            // Fehler über die bestehende Fehlerbehandlung anzeigen
            FxExceptionHandler.show(failure);
        }
    }
}

