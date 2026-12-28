package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.PlantAssesssmentService;
import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.PlantService;
import com.duenasworld.leafuno.application.PlantSpeciesService;
import com.duenasworld.leafuno.application.StartupService;
import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantUpdateDeleteInput;
import com.duenasworld.leafuno.application.dto.PlantWateringConfirmationInput;
import com.duenasworld.leafuno.domain.errorHandling.NotFoundException;
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import com.duenasworld.leafuno.domain.model.WateringStateReason;
import com.duenasworld.leafuno.domain.model.WateringStateResult;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javafx.scene.control.ListCell;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;


/**
 * FxMainController – der Fernbedienung der Oberfläche
 * Gehört zur FXML-Datei: Alle Buttons, Labels und Eingabefelder aus plant-view.fxml steuert man über ihn.
 * Wegen @Component ist auch er eine Spring-Bean – deshalb kannst du ihm Services übergeben.
 */


@Component
public class FxMainController {

    // Die Services aus dem Backend (application-Paket). Spring übergibt sie automatisch über den Konstruktor.
    private final PlantService plantService;
    private final LocationService locationService;
    private final PlantSpeciesService plantSpeciesService;
    private final PlantAssesssmentService plantAssesssmentService;

    // Giessinformationen nach Pflanzen-ID speichern
    private final Map<String, WateringStateResult> wateringByPlantId =
            new HashMap<>();

    private final StartupService startupService;

    // Name der Person, die die App benutzt (app.user.name in application.properties).
    // Wird beim Erfassen als "createdBy" mitgegeben.
    private final String userName;

    public FxMainController(PlantService plantService,
                            LocationService locationService,
                            PlantSpeciesService plantSpeciesService,
                            PlantAssesssmentService plantAssesssmentService,
                            StartupService startupService,
                            @Value("${app.user.name:System}") String userName) {
        this.plantService = plantService;
        this.locationService = locationService;
        this.plantSpeciesService = plantSpeciesService;
        this.plantAssesssmentService = plantAssesssmentService;
        this.startupService = startupService;
        this.userName = userName;
    }

    // Zeigt Warnmeldungen beim Laden der Daten an
    @FXML
    private Label statusLabel;

    @FXML
    private ListView<Location> locationListView;

    // Liste der Pflanzen des ausgewählten Standorts
    @FXML
    private ListView<Plant> plantListView;

    // Suchfeld im Kopfbereich
    @FXML
    private TextField plantSearchField;

    // Alle geladenen Pflanzen für die Suche
    private List<Plant> allPlants = List.of();

    // Dynamische Überschrift der Pflanzenliste
    @FXML
    private Label plantListHeading;

    // Licht- und Temperaturstufe des ausgewählten Standorts
    @FXML
    private Label locationLevelsLabel;

    // Statusfilter über der Pflanzenliste
    @FXML
    private ToggleGroup statusFilterGroup;

    @FXML
    private ToggleButton allFilterButton;

    @FXML
    private ToggleButton dueFilterButton;

    @FXML
    private ToggleButton soonFilterButton;

    @FXML
    Button wateredButton;

    @FXML
    private Button editPlantButton;

    @FXML
    private Button deletePlantButton;

    @FXML
    private Button deleteLocationButton;

    @FXML
    private Label wateringDetailsLabel;

    // Grösse des Fotos in der Detailansicht
    private static final double DETAIL_PHOTO_WIDTH = 248;
    private static final double DETAIL_PHOTO_HEIGHT = 150;

    // Foto der Pflanzenart mit Bildnachweis

    @FXML
    private ImageView detailImageView;

    @FXML
    private Label detailImageCreditLabel;

    // Allgemeine Pflanzeninformationen

    @FXML
    private Label detailNameLabel;

    @FXML
    private Label detailSpeciesLabel;

    @FXML
    private Label detailLocationLabel;


// Giessinformationen

    @FXML
    private Label wateringStatusLabel;

    @FXML
    private Label nextWateringLabel;


// Lichtbewertung

    @FXML
    private Label lightStatusLabel;

    @FXML
    private Label lightReasonLabel;


// Temperaturbewertung

    @FXML
    private Label temperatureStatusLabel;

    @FXML
    private Label temperatureReasonLabel;

    @FXML
    public void initialize() {

        // Gespeicherte Standorte und Pflanzen aus den JSON-Dateien laden, bevor etwas angezeigt wird.
        LoadAllDataResult loadResult = startupService.loadAllDataAtStart();


        // Warnungen beim Laden der Daten anzeigen
        if (!loadResult.warnings().isEmpty()) {

            // Technische Informationen ins Log schreiben
            System.getLogger(FxMainController.class.getName())
                    .log(System.Logger.Level.WARNING,
                            "Recoverable data warnings: "
                                    + loadResult.warnings());

            // Benutzerfreundliche Meldungen erstellen
            statusLabel.setText(
                    loadResult.warnings().stream()
                            .map(warning ->
                                    DisplayTexts.text("userCode", warning.code())
                                            + (warning.context() == null
                                            ? ""
                                            : " (" + warning.context() + ")"))
                            .collect(java.util.stream.Collectors.joining("\n"))
            );

            // Label nur bei vorhandenen Warnungen anzeigen
            statusLabel.setVisible(true);
            statusLabel.setManaged(true);
        }

        locationListView.setCellFactory(_ -> new ListCell<>() {

            {
                // Lange Standortnamen umbrechen statt abschneiden
                setWrapText(true);
                setPrefWidth(0);
            }

            @Override
            protected void updateItem(Location item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null
                        ? null
                        : formatLocation(item) + " (" + countPlantsAt(item) + ")");
            }
        });
        refreshLocations();

        // Reagiert auf die Auswahl eines Standorts
        locationListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((_, _, newLocation) -> {

                    // Löschen nur bei ausgewähltem Standort erlauben
                    deleteLocationButton.setDisable(newLocation == null);

                    // Eine Standortauswahl beendet die globale Suche
                    if (newLocation != null
                            && !plantSearchField.getText().isEmpty()) {

                        plantSearchField.clear();

                    } else {

                        applyPlantFilter();
                    }

                });
        // Reagiert auf die Auswahl einer Pflanze
        plantListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((_, _, newPlant) -> {

                    // Detailinformationen der ausgewählten Pflanze anzeigen
                    showPlantDetails(newPlant);

                    // Keine Pflanze ausgewählt
                    if (newPlant == null) {

                        wateringDetailsLabel.setText(
                                DisplayTexts.text("ui.main.hint.choosePlantDetails")
                        );

                    } else {

                        // Letztes Giessdatum der ausgewählten Pflanze
                        var date = newPlant.getLastWateredDate();

                        // Giessdatum formatiert anzeigen
                        wateringDetailsLabel.setText(
                                date == null
                                        ? DisplayTexts.text("ui.main.watering.none")
                                        : DisplayTexts.format(
                                        "ui.main.watering.last",
                                        date.format(
                                                DateTimeFormatter
                                                        .ofLocalizedDate(
                                                                FormatStyle.MEDIUM
                                                        )
                                        )
                                )
                        );
                    }
                });

        // Prüfen, ob keine Pflanze ausgewählt ist
        var noPlantSelected = plantListView
                .getSelectionModel()
                .selectedItemProperty()
                .isNull();

        // Buttons automatisch deaktivieren oder aktivieren
        wateredButton.disableProperty().bind(noPlantSelected);
        editPlantButton.disableProperty().bind(noPlantSelected);
        deletePlantButton.disableProperty().bind(noPlantSelected);

        // Giessstatus nur anzeigen, wenn ein Text vorhanden ist
        wateringStatusLabel.visibleProperty().bind(
                wateringStatusLabel.textProperty().isNotEmpty()
        );

        // Keinen Platz für einen ausgeblendeten Giessstatus reservieren
        wateringStatusLabel.managedProperty().bind(
                wateringStatusLabel.visibleProperty()
        );

        // Lichtbewertung nur anzeigen, wenn Text vorhanden ist
        lightStatusLabel.visibleProperty().bind(
                lightStatusLabel.textProperty().isNotEmpty()
        );

        lightStatusLabel.managedProperty().bind(
                lightStatusLabel.visibleProperty()
        );

// Temperaturbewertung nur anzeigen, wenn Text vorhanden ist
        temperatureStatusLabel.visibleProperty().bind(
                temperatureStatusLabel.textProperty().isNotEmpty()
        );

        temperatureStatusLabel.managedProperty().bind(
                temperatureStatusLabel.visibleProperty()
        );


        // Stufen des Standorts nur anzeigen, wenn ein Standort ausgewählt ist
        locationLevelsLabel.visibleProperty().bind(
                locationLevelsLabel.textProperty().isNotEmpty()
        );

        locationLevelsLabel.managedProperty().bind(
                locationLevelsLabel.visibleProperty()
        );

        // Darstellung der Pflanzenliste vorbereiten
        configurePlantList();

        // Auf Änderungen im Suchfeld reagieren
        plantSearchField.textProperty().addListener(
                (_, _, newText) -> {

                    // Suche über alle Standorte ermöglichen
                    if (!newText.isBlank()
                            && !locationListView
                            .getSelectionModel().isEmpty()) {

                        locationListView
                                .getSelectionModel()
                                .clearSelection();

                    } else {

                        // Pflanzenliste beim Tippen aktualisieren
                        applyPlantFilter();
                    }
                }
        );

        // Auf einen Wechsel des Statusfilters reagieren
        statusFilterGroup.selectedToggleProperty().addListener(
                (_, oldFilter, newFilter) -> {

                    if (newFilter == null) {

                        // Klick auf den aktiven Filter: Er bleibt ausgewählt
                        oldFilter.setSelected(true);

                    } else {

                        applyPlantFilter();
                    }
                }
        );

        // Beim Start alle Pflanzen laden
        refreshPlants();

    }
    /**
     * Hebt die Standortauswahl auf und zeigt
     * dadurch wieder alle Pflanzen an.
     */
    @FXML
    private void showAllPlants() {

        // Suchfeld leeren
        plantSearchField.clear();

        // Statusfilter zurücksetzen
        allFilterButton.setSelected(true);

        // Standortauswahl zurücksetzen
        locationListView.getSelectionModel().clearSelection();
    }

    /**
     * Konfiguriert die Pflanzenliste mit Pflanzenkarten
     * und den zugehörigen Giessinformationen.
     */
    private void configurePlantList() {

        plantListView.setCellFactory(_ -> new PlantCardCell(

                // Pflanzenart ermitteln
                plant -> plantSpeciesService
                        .findSpeciesById(plant.getPlantSpeciesId())
                        .map(PlantSpecies::getName)
                        .orElse("—"),

                // Standort ermitteln
                plant -> locationService
                        .findLocationById(plant.getLocationId())
                        .map(this::formatLocation)
                        .orElse("—"),

                // Giessinformationen aus der Map holen
                plant -> wateringByPlantId.get(plant.getId())
        ));
    }

    /**
     * Aktualisiert die Pflanzenliste abhängig vom ausgewählten Standort.
     * Ohne Standortauswahl werden alle Pflanzen angezeigt.
     */
    private void refreshPlants() {

        // Bisherige Giessinformationen entfernen
        wateringByPlantId.clear();

        // Aktuelle Giessinformationen aller Pflanzen laden
        for (var result : plantAssesssmentService
                .getPlantWateringStateForAllPlants()
                .results()) {

            wateringByPlantId.put(
                    result.plant().getId(),
                    result
            );
        }

        // Alle Pflanzen aus dem Backend laden
        allPlants = plantService.getAllPlants();

        // Anzahl Pflanzen pro Standort neu anzeigen
        locationListView.refresh();

        // Pflanzenliste entsprechend der Filter aktualisieren
        applyPlantFilter();
    }

    /**
     * Filtert die bereits geladenen Pflanzen nach
     * Standort, Suchbegriff und Giessstatus.
     */
    private void applyPlantFilter() {

        // Aktuell ausgewählten Standort ermitteln
        Location selectedLocation = locationListView
                .getSelectionModel()
                .getSelectedItem();

        // Suchbegriff vorbereiten
        String query = plantSearchField.getText()
                .strip()
                .toLowerCase(Locale.ROOT);

        // Pflanzen nach Standort und Suchbegriff filtern
        List<Plant> matchingPlants = allPlants.stream()
                .filter(plant -> selectedLocation == null
                        || selectedLocation.getId()
                        .equals(plant.getLocationId()))
                .filter(plant -> query.isEmpty()
                        || matchesPlantSearch(plant, query))
                .toList();

        // Anzahl Pflanzen in den Filter-Buttons anzeigen
        updateFilterCounts(matchingPlants);

        // Zusätzlich nach dem gewählten Giessstatus filtern
        WateringFilter filter = selectedFilter();

        List<Plant> filteredPlants = matchingPlants.stream()
                .filter(plant -> filter.matches(wateringReasonOf(plant)))
                .toList();

        // Bisherige Auswahl zurücksetzen
        plantListView.getSelectionModel().clearSelection();

        // Pflanzenliste aktualisieren
        plantListView.getItems().setAll(filteredPlants);

        // Hinweis für eine leere Pflanzenliste erstellen
        Label emptyMessage = new Label();

        emptyMessage.getStyleClass().add("empty-message");
        emptyMessage.setWrapText(true);

        // Passende mehrsprachige Meldung auswählen
        if (!matchingPlants.isEmpty()) {
            // Nur der Statusfilter blendet alle Pflanzen aus
            emptyMessage.setText(
                    DisplayTexts.text("ui.main.filter.empty")
            );
        } else if (query.isEmpty()) {
            emptyMessage.setText(
                    DisplayTexts.text("ui.main.plants.empty")
            );
        } else {
            emptyMessage.setText(
                    DisplayTexts.text("ui.main.search.noResults")
            );
        }

        // Hinweis nur bei einer leeren Liste anzeigen
        plantListView.setPlaceholder(emptyMessage);

        // Überschrift aktualisieren
        if (selectedLocation == null) {

            plantListHeading.setText(
                    DisplayTexts.text("ui.main.heading.myPlants")
            );
            locationLevelsLabel.setText("");

        } else {

            plantListHeading.setText(
                    formatLocation(selectedLocation)
            );
            locationLevelsLabel.setText(
                    formatLocationLevels(selectedLocation)
            );
        }
    }

    /**
     * Gibt den Statusfilter zum gedrückten Filter-Button zurück.
     */
    private WateringFilter selectedFilter() {

        if (dueFilterButton.isSelected()) {
            return WateringFilter.DUE;
        }

        if (soonFilterButton.isSelected()) {
            return WateringFilter.DUE_SOON;
        }

        return WateringFilter.ALL;
    }

    /**
     * Holt den vom Backend berechneten Giessstatus einer Pflanze.
     */
    private WateringStateReason wateringReasonOf(Plant plant) {

        WateringStateResult result = wateringByPlantId.get(plant.getId());

        return result == null ? WateringStateReason.UNKNOWN : result.reason();
    }

    /**
     * Zeigt in jedem Filter-Button, wie viele Pflanzen er liefert.
     * Standort und Suchbegriff sind dabei bereits berücksichtigt.
     */
    private void updateFilterCounts(List<Plant> plants) {

        long dueCount = countMatching(plants, WateringFilter.DUE);
        long soonCount = countMatching(plants, WateringFilter.DUE_SOON);

        allFilterButton.setText(
                DisplayTexts.format("ui.main.filter.all", plants.size()));
        dueFilterButton.setText(
                DisplayTexts.format("ui.main.filter.due", dueCount));
        soonFilterButton.setText(
                DisplayTexts.format("ui.main.filter.soon", soonCount));
    }

    /**
     * Zählt die Pflanzen, die zu einem Statusfilter passen.
     */
    private long countMatching(List<Plant> plants, WateringFilter filter) {

        return plants.stream()
                .filter(plant -> filter.matches(wateringReasonOf(plant)))
                .count();
    }

    /**
     * Zählt die Pflanzen an einem Standort.
     */
    private long countPlantsAt(Location location) {

        return allPlants.stream()
                .filter(plant -> location.getId().equals(plant.getLocationId()))
                .count();
    }

    /**
     * Prüft, ob eine Pflanze zum Suchbegriff passt.
     */
    private boolean matchesPlantSearch(Plant plant, String query) {

        // Persönlichen Pflanzennamen durchsuchen
        if (containsQuery(plant.getPersonalName(), query)) {
            return true;
        }

        // Pflanzenart und botanischen Namen durchsuchen
        boolean matchesSpecies = plantSpeciesService
                .findSpeciesById(plant.getPlantSpeciesId())
                .map(species -> containsQuery(species.getName(), query)
                        || containsQuery(species.getBotanicalName(), query))
                .orElse(false);

        // Standort durchsuchen
        return matchesSpecies || locationService
                .findLocationById(plant.getLocationId())
                .map(this::formatLocation)
                .map(location -> containsQuery(location, query))
                .orElse(false);
    }

    /**
     * Vergleicht Texte unabhängig von Gross- und Kleinschreibung.
     */
    private static boolean containsQuery(String value, String query) {
        return value != null
                && value.toLowerCase(Locale.ROOT).contains(query);
    }
    /**
     * Gibt die aktuell ausgewählte Pflanze zurück.
     * Wenn keine Pflanze ausgewählt ist, wird null zurückgegeben.
     */
    private Plant getSelectedPlant() {

        return plantListView.getSelectionModel().getSelectedItem();
    }

    /**
     * Zeigt die Detailinformationen der ausgewählten Pflanze an.
     */
    private void showPlantDetails(Plant plant) {

        // Keine Pflanze ausgewählt
        if (plant == null) {

            // Foto und Bildnachweis entfernen
            detailImageView.setImage(null);
            detailImageView.setManaged(false);
            detailImageCreditLabel.setText("");
            detailImageCreditLabel.setManaged(false);

            // Allgemeine Pflanzeninformationen entfernen
            detailNameLabel.setText("");
            detailSpeciesLabel.setText("");
            detailLocationLabel.setText("");

            // Lichtbewertung entfernen
            lightStatusLabel.setText("");
            lightReasonLabel.setText("");

            // Temperaturbewertung entfernen
            temperatureStatusLabel.setText("");
            temperatureReasonLabel.setText("");
            wateringStatusLabel.setText("");
            nextWateringLabel.setText("");
            return;
        }

        // Foto der Pflanzenart anzeigen
        showPlantPhoto(plant.getPlantSpeciesId());

        // Persönlichen Namen der Pflanze anzeigen
        detailNameLabel.setText(plant.getPersonalName());

        // Zugehörige Pflanzenart aus dem Backend laden
        String speciesName = plantSpeciesService
                .findSpeciesById(plant.getPlantSpeciesId())
                .map(species -> species.getName()
                        + " (" + species.getBotanicalName() + ")")
                .orElse("–");

        // Pflanzenart mit übersetzter Beschriftung anzeigen
        detailSpeciesLabel.setText(
                DisplayTexts.format("ui.main.detail.species", speciesName)
        );

        // Zugehörigen Standort aus dem Backend laden
        String locationName = locationService
                .findLocationById(plant.getLocationId())
                .map(this::formatLocation)
                .orElse("–");

        // Standort mit übersetzter Beschriftung anzeigen
        detailLocationLabel.setText(
                DisplayTexts.format("ui.main.detail.location", locationName)
        );

        // Standortbewertung anzeigen
        showPlantAssessment(plant);

        // Giessinformationen anzeigen
        showWateringDetails(plant);
    }

    /**
     * Zeigt das Foto der Pflanzenart mit Bildnachweis an.
     * Der vollständige Bildnachweis erscheint als Tooltip.
     */
    private void showPlantPhoto(String speciesId) {

        SpeciesImages.show(detailImageView, speciesId,
                DETAIL_PHOTO_WIDTH, DETAIL_PHOTO_HEIGHT);
        detailImageView.setManaged(true);

        String credit = SpeciesImages.shortCredit(speciesId);

        detailImageCreditLabel.setText(credit);
        detailImageCreditLabel.setManaged(!credit.isEmpty());
        detailImageCreditLabel.setTooltip(credit.isEmpty()
                ? null
                : new Tooltip(SpeciesImages.fullCredit(speciesId)));
    }

    /**
     * Zeigt die Licht- und Temperaturbewertung
     * der ausgewählten Pflanze an.
     */
    private void showPlantAssessment(Plant plant) {

        // Lichtbewertung aus dem Backend holen
        var lightAssessment =
                plantAssesssmentService.getLightAssessmentForPlant(
                        plant.getId()
                );

        // Lichtbewertung übersetzen
        String lightStatus = DisplayTexts.text(
                "suitability",
                lightAssessment.suitability()
        );

        // Begründung der Lichtbewertung übersetzen
        String lightReason = DisplayTexts.text(
                "reason",
                lightAssessment.reason()
        );

        // Lichtinformationen anzeigen
        lightStatusLabel.setText(
                DisplayTexts.format(
                        "ui.main.detail.light",
                        lightStatus
                )
        );

        lightReasonLabel.setText(lightReason);

        // Lichtbewertung farblich darstellen
        StatusStyles.applySuitability(
                lightStatusLabel,
                lightAssessment.suitability()
        );

        // Temperaturbewertung aus dem Backend holen
        var temperatureAssessment =
                plantAssesssmentService.getTemperatureAssessmentForPlant(
                        plant.getId()
                );

        // Temperaturbewertung übersetzen
        String temperatureStatus = DisplayTexts.text(
                "suitability",
                temperatureAssessment.suitability()
        );

        // Begründung der Temperaturbewertung übersetzen
        String temperatureReason = DisplayTexts.text(
                "reason",
                temperatureAssessment.reason()
        );

        // Temperaturinformationen anzeigen
        temperatureStatusLabel.setText(
                DisplayTexts.format(
                        "ui.main.detail.temperature",
                        temperatureStatus
                )
        );

        temperatureReasonLabel.setText(temperatureReason);

        // Temperaturbewertung farblich darstellen
        StatusStyles.applySuitability(
                temperatureStatusLabel,
                temperatureAssessment.suitability()
        );
    }
    // Giessstatus und nächstes Giessdatum anzeigen
    private void showWateringDetails(Plant plant) {

        // Giessinformationen der ausgewählten Pflanze suchen
        var wateringState = plantAssesssmentService
                .getPlantWateringStateForAllPlants()
                .results()
                .stream()
                .filter(result -> plant.getId().equals(result.plant().getId()))
                .findFirst();

        // Falls keine Giessinformationen vorhanden sind
        if (wateringState.isEmpty()) {
            wateringStatusLabel.setText(
                    DisplayTexts.text("wateringStateReason.UNKNOWN")
            );

            // Unbekannten Giessstatus grau darstellen
            StatusStyles.applyWatering(
                    wateringStatusLabel,
                    WateringStateReason.UNKNOWN
            );

            nextWateringLabel.setText("");
            return;
        }

        var result = wateringState.get();

        // Giessstatus anzeigen
        wateringStatusLabel.setText(
                DisplayTexts.text("wateringStateReason", result.reason())
        );

        // Giessstatus farblich darstellen
        StatusStyles.applyWatering(
                wateringStatusLabel,
                result.reason()
        );

        // Nächstes Giessdatum anzeigen
        if (result.nextWateringDate() != null) {
            nextWateringLabel.setText(
                    DisplayTexts.format(
                            "ui.main.watering.next",
                            result.nextWateringDate().format(
                                    DateTimeFormatter.ofLocalizedDate(
                                            FormatStyle.MEDIUM
                                    )
                            )
                    )
            );
        } else {
            nextWateringLabel.setText("");
        }
    }

    private void refreshLocations() {
        locationListView.getItems().setAll(locationService.getAllLocations());
    }

    private String formatLocation(Location location) {
        String spot = location.getSpotName();
        return spot == null || spot.isBlank()
                ? location.getLocationName()
                : location.getLocationName() + " – " + spot;
    }

    /**
     * Gibt Licht- und Temperaturstufe eines Standorts als Text zurück,
     * z. B. «Licht: hell · Temperatur: warm».
     */
    private String formatLocationLevels(Location location) {
        return DisplayTexts.format("ui.main.detail.light",
                DisplayTexts.text("lightLevel", location.getLightLevel()))
                + " · "
                + DisplayTexts.format("ui.main.detail.temperature",
                DisplayTexts.text("temperatureLevel", location.getTemperatureLevel()));
    }

    /**
     * Zeigt die Fehlermeldung an. Existiert der Eintrag nicht mehr,
     * werden Standorte und Pflanzen danach neu geladen.
     */
    private void showFailure(RuntimeException exception) {
        FxExceptionHandler.show(exception);

        if (exception instanceof NotFoundException) {
            refreshLocations();
            refreshPlants();
        }
    }

    /**
     * Öffnet den Artenkatalog in einem eigenen Fenster.
     */
    @FXML
    private void openSpeciesCatalog() throws IOException {

        // FXML-Datei mit den aktuellen Übersetzungen vorbereiten
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/species-catalog-view.fxml"),
                DisplayTexts.bundle()
        );

        // Neues Fenster erstellen
        Stage window = new Stage();

        // Fenstertitel festlegen
        window.setTitle(DisplayTexts.text("ui.catalog.title"));

        // Hauptfenster als übergeordnetes Fenster festlegen
        window.initOwner(locationListView.getScene().getWindow());

        // Hauptfenster während der Anzeige des Katalogs sperren
        window.initModality(Modality.WINDOW_MODAL);

        // FXML laden und die Szene erstellen
        window.setScene(new Scene(loader.load()));

        // Controller des Artenkatalogs holen
        SpeciesCatalogController controller = loader.getController();

        // Bestehenden Backend-Service übergeben
        controller.setServices(plantSpeciesService);

        // Fenster anzeigen
        window.show();
    }

    @FXML
    private void openLocationDialog() throws IOException {

        showLocationDialog(null);
    }

    private void showLocationDialog(Location location) throws IOException {

        // Mit der Sprachdatei laden: Texte mit % im FXML (z. B. %ui.location.label.name) werden übersetzt.
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/location-dialog.fxml"), DisplayTexts.bundle());

        Stage window = new Stage(); // neues Fenster für den Dialog
        window.setTitle(DisplayTexts.text(location == null ? "ui.location.title.add" : "ui.location.title.edit"));
        // Dialog gehört zum Hauptfenster und sperrt es, bis er geschlossen ist: so kann er nicht doppelt offen sein.
        window.initOwner(locationListView.getScene().getWindow());
        window.initModality(Modality.WINDOW_MODAL);
        window.setResizable(false);
        window.setScene(new Scene(loader.load())); // FXML laden und als Inhalt ins Fenster setzen
        LocationDialogController locationDialogController = loader.getController();
        locationDialogController.setServices(locationService, userName);

        if (location != null) {
            locationDialogController.fillForm(location);
        }

        window.setOnHidden(_ -> {
            refreshLocations();
            refreshPlants();
        });
        window.show(); // Dialog anzeigen
    }

    @FXML
    private void openPlantDialog() throws IOException {

        if (locationService.getAllLocations().isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    DisplayTexts.text("ui.main.info.noLocation"))
                    .showAndWait();
            return;
        }

        if (plantSpeciesService.getAllSpecies().isEmpty()) {
            new Alert(Alert.AlertType.WARNING,
                    DisplayTexts.text("ui.main.error.catalogEmpty")).showAndWait();
            return;
        }

        showPlantDialog(null);
    }

    private void showPlantDialog(Plant plant) throws IOException {

        // Mit der Sprachdatei laden: Texte mit % im FXML (z. B. %ui.plant.label.name) werden übersetzt.
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/plant-dialog.fxml"), DisplayTexts.bundle());

        Stage window = new Stage();
        window.setTitle(DisplayTexts.text(plant == null ? "ui.plant.title.add" : "ui.plant.title.edit"));
        // Dialog gehört zum Hauptfenster und sperrt es, bis er geschlossen ist: so kann er nicht doppelt offen sein.
        window.initOwner(locationListView.getScene().getWindow());
        window.initModality(Modality.WINDOW_MODAL);
        window.setResizable(false);
        window.setScene(new Scene(loader.load()));
        PlantDialogController dialogController = loader.getController();
        dialogController.setServices(plantService, plantSpeciesService, locationService, userName);

        if (plant != null) {
            dialogController.fillForm(plant);
        }

        window.setOnHidden(_ -> refreshPlants());
        window.show();
    }

    @FXML
    private void editSelectedPlant() throws IOException {
        Plant plant = getSelectedPlant();

        if (plant == null) {
            new Alert(Alert.AlertType.INFORMATION,
                    DisplayTexts.text("ui.main.info.choosePlant")).showAndWait();
            return;
        }
        showPlantDialog(plant);
    }

    @FXML
    private void editSelectedLocation() throws IOException {

        Location location = locationListView.getSelectionModel().getSelectedItem();

        if (location == null) {
            new Alert(Alert.AlertType.INFORMATION,
                    DisplayTexts.text("ui.main.info.chooseLocation")).showAndWait();
            return;
        }
        showLocationDialog(location);
    }

    private boolean confirmPlantDeletion(Plant plant) {
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                DisplayTexts.format("ui.main.confirm.delete", plant.getPersonalName()),
                ButtonType.OK,
                ButtonType.CANCEL
        );
        confirmation.setTitle(DisplayTexts.text("ui.main.button.deletePlant"));
        confirmation.setHeaderText(null);
        return confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /**
     * Löscht die gewählte Pflanze nach einer Rückfrage («Pflanze löschen»-Button).
     */
    @FXML
    private void deleteSelectedPlant() {
        Plant plant = getSelectedPlant();
        if (plant == null) {
            new Alert(Alert.AlertType.INFORMATION,
                    DisplayTexts.text("ui.main.info.choosePlant")).showAndWait();
            return;
        }

        if (!confirmPlantDeletion(plant)) {
            return;
        }

        // Zum Löschen braucht das Backend die ID und wer löscht; die übrigen Werte geben wir unverändert mit.
        PlantUpdateDeleteInput input = new PlantUpdateDeleteInput(
                plant.getId(),
                plant.getPersonalName(),
                plant.getPlantSpeciesId(),
                plant.getLocationId(),
                plant.getLastWateredDate(),
                plant.getPlantNotes(),
                userName
        );
        // Bei einem Problem wirft das Backend eine Exception; FxExceptionHandler zeigt die passende Meldung an.
        try {
            plantService.deletePlant(input);
        } catch (RuntimeException exception) {
            showFailure(exception);
            return;
        }

        // Liste neu aufbauen: Die Pflanze verschwindet, die Auswahl ist danach leer.
        refreshPlants();
    }

    /**
     * Setzt das Giessdatum der gewählten Pflanze auf heute («Gegossen»-Button).
     */
    @FXML
    private void markSelectedPlantWatered() {
        Plant plant = getSelectedPlant();
        if (plant == null) {
            new Alert(Alert.AlertType.INFORMATION,
                    DisplayTexts.text("ui.main.info.choosePlant")).showAndWait();
            return;
        }

        PlantWateringConfirmationInput input =
                new PlantWateringConfirmationInput(plant.getId(), userName);
        // Bei einem Problem wirft das Backend eine Exception; FxExceptionHandler zeigt die passende Meldung an.
        try {
            plantService.setNewWateringDate(input);
        } catch (RuntimeException exception) {
            showFailure(exception);
            return;
        }

        // Liste neu aufbauen und dieselbe Pflanze wieder auswählen, damit unten das neue Datum steht.
        refreshPlants();
        selectPlant(plant.getId());
    }

    /**
     * Wählt eine Pflanze anhand ihrer ID
     * in der aktuellen Pflanzenliste aus.
     */
    private void selectPlant(String plantId) {

        // Alle angezeigten Pflanzen durchlaufen
        for (Plant plant : plantListView.getItems()) {

            // Prüfen, ob die Pflanzen-ID übereinstimmt
            if (plant.getId().equals(plantId)) {

                // Gefundene Pflanze auswählen
                plantListView.getSelectionModel().select(plant);

                return;
            }
        }
    }

    /**
     * Löscht den gewählten Standort nach einer Rückfrage («Standort löschen»-Button).
     * Ein Standort, dem noch Pflanzen zugeordnet sind, wird nicht gelöscht.
     */
    @FXML
    private void deleteSelectedLocation() {
        Location location = locationListView.getSelectionModel().getSelectedItem();
        if (location == null) {
            new Alert(Alert.AlertType.INFORMATION,
                    DisplayTexts.text("ui.main.info.chooseLocation")).showAndWait();
            return;
        }

        // Zuerst prüfen, ob noch Pflanzen am Standort stehen – dann gar nicht erst fragen.
        List<String> plantNames = locationService.plantsAssignedToLocation(location.getId());
        if (!plantNames.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    DisplayTexts.text("userCode", UserCode.LOCATION_HAS_STILL_PLANTS)
                            + ": " + String.join(", ", plantNames)).showAndWait();
            return;
        }

        if (!confirmLocationDeletion(location)) {
            return;
        }

        LocationUpdateDeleteInput input = new LocationUpdateDeleteInput(
                location.getId(),
                location.getLocationName(),
                location.getSpotName(),
                location.getLightLevel(),
                location.getTemperatureLevel(),
                location.getLocationNotes(),
                userName
        );

        // Bei einem Problem wirft das Backend eine Exception; FxExceptionHandler zeigt die passende Meldung an.
        try {
            locationService.deleteLocation(input);
        } catch (RuntimeException exception) {
            showFailure(exception);
            return;
        }

        // Standortliste und «Meine Pflanzen» neu aufbauen, dort steht der Standort ebenfalls.
        refreshLocations();
        refreshPlants();
    }

    /**
     * Fragt nach, ob der Standort wirklich gelöscht werden soll.
     */
    private boolean confirmLocationDeletion(Location location) {
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                DisplayTexts.format("ui.main.confirm.delete", formatLocation(location)),
                ButtonType.OK,
                ButtonType.CANCEL
        );
        confirmation.setTitle(DisplayTexts.text("ui.main.button.deleteLocation"));
        confirmation.setHeaderText(null);
        return confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
