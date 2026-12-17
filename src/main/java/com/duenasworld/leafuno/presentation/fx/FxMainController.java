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
import com.duenasworld.leafuno.domain.errorHandling.UserCode;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import javafx.fxml.FXML;
import javafx.scene.control.*;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * FxMainController – der Fernbedienung der Oberfläche
 * Gehört zur FXML-Datei: Alle Buttons, Labels und Eingabefelder aus plant-view.fxml steuert man über ihn.
 * Wegen @Component ist auch er eine Spring-Bean – deshalb kannst du ihm Services übergeben.
 */


@Component
public class FxMainController {

//    private final HelloService helloService;
//
//    public FxMainController(HelloService helloService) {
//        this.helloService = helloService;
//    }
//
//    @FXML
//    private Label welcomeLabel;

//    @FXML
//    public void initialize() {
//        welcomeLabel.setText(helloService.greet());
//    }

    // Die Services aus dem Backend (application-Paket). Spring übergibt sie automatisch über den Konstruktor.
    private final PlantService plantService;
    private final LocationService locationService;
    private final PlantSpeciesService plantSpeciesService;
    private final PlantAssesssmentService plantAssesssmentService;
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

    @FXML
    private ListView<String> speciesListView;

    @FXML
    private Button resetSpeciesCatalogButton;

    @FXML
    private Label speciesSelectionLabel;

    @FXML
    private ListView<Location> locationListView;

    @FXML
    private TreeView<String> plantTreeView;

    @FXML
    Button wateredButton;

    @FXML
    private Button deleteLocationButton;

    @FXML
    private Label wateringDetailsLabel;

    private final Map<TreeItem<String>, Plant> plantsbyNode = new HashMap<>();


    @FXML
    public void initialize() {
        resetSpeciesCatalogButton.setText(DisplayTexts.text("catalog.reset.button"));
        // Gespeicherte Standorte und Pflanzen aus den JSON-Dateien laden, bevor etwas angezeigt wird.
        LoadAllDataResult loadResult = startupService.loadAllDataAtStart();

        refreshSpeciesList();

        // Meldungen beim Laden (Katalog oder Bestandsdateien): Details ins Log, verständlicher Hinweis in der Oberfläche.
        if (!loadResult.warnings().isEmpty()) {
            System.getLogger(FxMainController.class.getName())
                    .log(System.Logger.Level.WARNING, "Recoverable data warnings: " + loadResult.warnings());
            speciesSelectionLabel.setText(loadResult.warnings().stream()
                    .map(warning -> DisplayTexts.text("userCode", warning.code())
                            + (warning.context() == null ? "" : " (" + warning.context() + ")"))
                    .collect(java.util.stream.Collectors.joining("\n")));
        }

        locationListView.setCellFactory(list -> new ListCell<>() {
            protected void updateItem(Location item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatLocation(item));
            }
        });
        refreshLocations();

        // «Standort löschen» ist nur aktiv, wenn in der Standortliste ein Standort gewählt ist.
        locationListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldLocation, newLocation) -> deleteLocationButton.setDisable(newLocation == null));

        refreshPlants();
        plantTreeView.getSelectionModel().selectedItemProperty().addListener((observable, oldNode, newNode) -> {
                    Plant plant = getSelectedPlant();
                    // «Gegossen» ist nur aktiv, wenn eine Pflanze (nicht ein Standort) gewählt ist.
                    wateredButton.setDisable(plant == null);
                    if (plant == null) {
                        wateringDetailsLabel.setText (DisplayTexts.text("ui.main.hint.choosePlantForWatering"));
                    } else {
                        var date = plant.getLastWateredDate();
                        wateringDetailsLabel.setText(
                                date == null
                                        ? DisplayTexts.text("ui.main.watering.none")
                                        // Datum im Format der Systemsprache, z. B. 13.12.2026 (de) oder 13 Dec 2026 (en).
                                        : DisplayTexts.format("ui.main.watering.last",
                                                date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)))

                        );
                    }
                }

        );
    }

    private void refreshPlants() {
        plantsbyNode.clear();
        TreeItem<String> root = new TreeItem<>(DisplayTexts.text("ui.main.heading.myPlants"));
        root.setExpanded(true);
        Map<String, TreeItem<String>> locationNodes = new HashMap<>();

        for (Location location : locationService.getAllLocations()) {
            TreeItem<String> locationNode = new TreeItem<>(formatLocation(location));
            locationNode.setExpanded(true);
            root.getChildren().add(locationNode);
            locationNodes.put(location.getId(), locationNode);
        }

        for (Plant plant : plantService.getAllPlants()) {
            String name = plant.getPersonalName();
            String label = plantSpeciesService.findSpeciesById(plant.getPlantSpeciesId())
                    .map(species -> name + " (" + species.getName() + ")")
                    .orElse(name);

            TreeItem<String> locationNode = locationNodes.get(plant.getLocationId());
            if (locationNode != null) {
                var assessment = plantAssesssmentService.getLightAssessmentForPlant(plant.getId());
                String lightStatus = DisplayTexts.text("suitability", assessment.suitability());
                String lightReason = DisplayTexts.text("reason", assessment.reason());

                var temperatureAssessment = plantAssesssmentService.getTemperatureAssessmentForPlant(plant.getId());
                String temperatureStatus = DisplayTexts.text("suitability", temperatureAssessment.suitability());
                String temperatureReason = DisplayTexts.text("reason", temperatureAssessment.reason());

                // Aufbau der Zeile steht in messages*.properties (ui.main.plantLine), {0} bis {4} = diese fünf Werte.
                TreeItem<String> plantNode = new TreeItem<>(DisplayTexts.format("ui.main.plantLine",
                        label, lightStatus, lightReason, temperatureStatus, temperatureReason));
                locationNode.getChildren().add(plantNode);
                plantsbyNode.put(plantNode, plant);

            }

        }
        plantTreeView.setRoot(root);

    }

    private Plant getSelectedPlant() {
        TreeItem<String> selectedNode = plantTreeView.getSelectionModel().getSelectedItem();
        return plantsbyNode.get(selectedNode);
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


    @FXML
    private void openLocationDialog() throws IOException {

        showLocationDialog(null);
    }

    private void showLocationDialog(Location location) throws IOException {

        // Mit der Sprachdatei laden: Texte mit % im FXML (z. B. %ui.location.label.name) werden übersetzt.
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/location-dialog.fxml"), DisplayTexts.bundle());

        Stage window = new Stage(); //Neues JavaFX-Fenster wird erzeugt
        window.setTitle(DisplayTexts.text(location == null ? "ui.location.title.add" : "ui.location.title.edit"));
        // Dialog gehört zum Hauptfenster und sperrt es, bis er geschlossen ist: so kann er nicht doppelt offen sein.
        window.initOwner(locationListView.getScene().getWindow());
        window.initModality(Modality.WINDOW_MODAL);
        window.setResizable(false);
        window.setScene(new Scene(loader.load())); //setScene erstellt eine Szene und legt es in einer fenster fest.
        LocationDialogController locationDialogController = loader.getController();
        locationDialogController.setServices(locationService, userName);

        if (location != null) {
            locationDialogController.fillForm(location);
        }

        window.setOnHidden(event -> {
            refreshLocations();
            refreshPlants();
        });
        window.show(); // mach das vorbereitete Fenster sichtbar sobald openLocationDialog aufgerufen wird.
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

        window.setOnHidden(event -> refreshPlants());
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
    private void refreshSpeciesList() {
        speciesListView.getItems().setAll(
                plantSpeciesService.getAllSpecies().stream()
                        .map(species -> species.getName()
                                + " (" + species.getBotanicalName() + ")")
                        .toList()
        );
    }

    /**
     * Shows a confirmation before replacing the editable catalogue with bundled defaults.
     * The reset is an agreed extension and has no separate requirement ID in the current specification.
     * @implNote Related catalogue persistence: SFA-01, NFA-02.
     */
    @FXML
    private void resetSpeciesCatalog() {
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                DisplayTexts.text("catalog.reset.confirm"),
                ButtonType.OK,
                ButtonType.CANCEL
        );
        confirmation.setTitle(DisplayTexts.text("catalog.reset.title"));
        confirmation.setHeaderText(null);
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            plantSpeciesService.resetToDefaultCatalog();
            refreshSpeciesList();
            new Alert(Alert.AlertType.INFORMATION,
                    DisplayTexts.text("catalog.reset.completed")).showAndWait();
        } catch (RuntimeException failure) {
            FxExceptionHandler.show(failure);
        }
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
            FxExceptionHandler.show(exception);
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

        // Optional.empty(): kein eigenes Datum mitgeben, das Backend nimmt dann das heutige Datum.
        PlantWateringConfirmationInput input =
                new PlantWateringConfirmationInput(plant.getId(), userName, Optional.empty());
        // Bei einem Problem wirft das Backend eine Exception; FxExceptionHandler zeigt die passende Meldung an.
        try {
            plantService.setNewWateringDate(input);
        } catch (RuntimeException exception) {
            FxExceptionHandler.show(exception);
            return;
        }

        // Liste neu aufbauen und dieselbe Pflanze wieder auswählen, damit unten das neue Datum steht.
        refreshPlants();
        selectPlant(plant.getId());
    }

    /**
     * Wählt die Pflanze mit dieser ID unter «Meine Pflanzen» aus.
     */
    private void selectPlant(String plantId) {
        for (Map.Entry<TreeItem<String>, Plant> entry : plantsbyNode.entrySet()) {
            if (entry.getValue().getId().equals(plantId)) {
                plantTreeView.getSelectionModel().select(entry.getKey());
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
            FxExceptionHandler.show(exception);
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
