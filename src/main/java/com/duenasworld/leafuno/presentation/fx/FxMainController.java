package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.PlantAssesssmentService;
import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.PlantService;
import com.duenasworld.leafuno.application.PlantSpeciesService;
import com.duenasworld.leafuno.application.PlantSpeciesManagementService;
import com.duenasworld.leafuno.application.StartupService;
import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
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
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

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
    private final PlantSpeciesManagementService plantSpeciesManagementService;
    private final PlantAssesssmentService plantAssesssmentService;
    private final StartupService startupService;

    // Name der Person, die die App benutzt (app.user.name in application.properties).
    // Wird beim Erfassen als "createdBy" mitgegeben.
    private final String userName;

    public FxMainController(PlantService plantService,
                            LocationService locationService,
                            PlantSpeciesService plantSpeciesService,
                            PlantSpeciesManagementService plantSpeciesManagementService,
                            PlantAssesssmentService plantAssesssmentService,
                            StartupService startupService,
                            @Value("${app.user.name:System}") String userName) {
        this.plantService = plantService;
        this.locationService = locationService;
        this.plantSpeciesService = plantSpeciesService;
        this.plantSpeciesManagementService = plantSpeciesManagementService;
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

        locationListView.setCellFactory(list -> new ListCell<Location>() {
            protected void updateItem(Location item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatLocation(item));
            }
        });
        refreshLocations();
        refreshPlants();
        plantTreeView.getSelectionModel().selectedItemProperty().addListener((observable, oldNode, newNode) -> {
                    Plant plant = getSelectedPlant();
                    if (plant == null) {
                        wateringDetailsLabel.setText("Wähle eine Pflanze, um das letzte Giessdatum zu sehen.");
                    } else {
                        var date = plant.getLastWateredDate();
                        wateringDetailsLabel.setText(
                                date == null
                                        ? "Kein Giessdatum erfasst."
                                        : "Zuletzt gegossen: " + date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))

                        );
                    }
                }

        );
    }

    private void refreshPlants() {
        plantsbyNode.clear();
        TreeItem<String> root = new TreeItem<>("Meine Pflanzen");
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
                String lightStatus = switch (assessment.suitability()) {
                    case SUITABLE -> "passt";
                    case PARTIALLY_SUITABLE -> "bedingt";
                    case NOT_SUITABLE -> "passt nicht";
                    case NOT_ASSESSED -> "nicht bewertet";
                };

                String lightReason = switch (assessment.reason()) {
                    case LIGHT_LEVEL_MATCH -> "Das licht passt zum Bedarf";
                    case LIGHT_ONE_LEVEL_TOO_DARK, LIGHT_LEVEL_TOO_DARK -> "Der Standort ist dunkler als benötigt";
                    case LIGHT_ONE_LEVEL_TOO_BRIGHT, LIGHT_LEVEL_TOO_BRIGHT -> "Der Standort ist heller als benötigt";
                    case NO_LIGHT_REQUIREMENT -> "Der Lichtbedarf der Art fehlt";
                    case NO_LOCATION_LIGHT_REQUIREMENT -> "Die Lichtstufe am Standort fehlt";
                    default -> "Die Lichtbewertung ist nicht verfügbar";
                };

                var temperatureAssessment = plantAssesssmentService.getTemperatureAssessmentForPlant(plant.getId());
                String temperatureStatus = switch (temperatureAssessment.suitability()) {
                    case SUITABLE -> "passt";
                    case PARTIALLY_SUITABLE -> "bedingt";
                    case NOT_SUITABLE -> "passt nicht";
                    case NOT_ASSESSED -> "nicht bewertet";
                };

                String temperatureReason = switch (temperatureAssessment.reason()) {
                    case TEMPERATURE_LEVEL_MATCH -> "Die Temperatur passt zum Bedarf";
                    case TEMPERATURE_ONE_LEVEL_TOO_COLD, TEMPERATURE_LEVEL_TOO_COLD ->
                            "Der Standort ist kühler als benötigt";
                    case TEMPERATURE_ONE_LEVEL_TOO_WARM, TEMPERATURE_LEVEL_TOO_WARM ->
                            "Der Standort ist wärmer als benötigt";
                    case NO_TEMPERATURE_REQUIREMENT -> "Der Temperaturbedarf der Art fehlt";
                    case NO_LOCATION_TEMPERATURE_LEVEL -> "Die Temperaturbewertung ist nicht verfügbar";
                    default -> "Die Temperaturbewertung ist nicht verfügbar";
                };
                TreeItem<String> plantNode = new TreeItem<>(
                        label + ". Licht: " + lightStatus + " _ " + lightReason
                                + " . Temperatur: " + temperatureStatus + " _" + temperatureReason
                );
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

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/location-dialog.fxml"));

        Stage window = new Stage(); //Neues JavaFX-Fenster wird erzeugt
        window.setTitle(location == null ? "Standort hinzufügen" : "Standort bearbeiten");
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
                    "Lege zuerst über „Standort hinzufügen“ einen Standort an.")
                    .showAndWait();
            return;
        }

        if (plantSpeciesService.getAllSpecies().isEmpty()) {
            new Alert(Alert.AlertType.WARNING,
                    "Der Pflanzenartenkatalog enthält keine Arten.").showAndWait();
            return;
        }

        showPlantDialog(null);
    }

    private void showPlantDialog(Plant plant) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/plant-dialog.fxml"));

        Stage window = new Stage();
        window.setTitle(plant == null ? "Pflanze hinzufügen" : "Pflanze bearbeiten");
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
                    "Wähle unter „Meine Pflanzen“ eine Pflanze aus.").showAndWait();
            return;
        }
        showPlantDialog(plant);
    }

    @FXML
    private void editSelectedLocation() throws IOException {

        Location location = locationListView.getSelectionModel().getSelectedItem();

        if (location == null) {
            new Alert(Alert.AlertType.INFORMATION,
                    "Wähle zuerst einen Standort aus.").showAndWait();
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
            plantSpeciesManagementService.resetToDefaultCatalog();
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
                "Möchtest du „" + plant.getPersonalName() + "“ wirklich löschen?",
                ButtonType.OK,
                ButtonType.CANCEL
        );
        confirmation.setTitle("Pflanze löschen");
        confirmation.setHeaderText(null);
        return confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

@FXML
private void deleteSelectedPlant() {
    Plant plant = getSelectedPlant();
    if (plant == null) {
        new Alert(Alert.AlertType.INFORMATION,
                "Wähle unter „Meine Pflanzen“ eine Pflanze aus.").showAndWait();
        return;
    }

    if (!confirmPlantDeletion(plant)) {
        return;
    }

    new Alert(Alert.AlertType.INFORMATION,
            "Das Löschen ist noch nicht verfügbar. Die Pflanze bleibt im Bestand.").showAndWait();
}
}
