package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.DataAssessment;
import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.PlantService;
import com.duenasworld.leafuno.application.PlantSpeciesService;
import com.duenasworld.leafuno.application.StartupService;
import com.duenasworld.leafuno.domain.model.AssessmentReason;
import com.duenasworld.leafuno.domain.model.AssessmentResult;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.Suitability;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/** Connects the main JavaFX view to the current application services. */
@Component
public class FxMainController {

    private final StartupService startupService;
    private final PlantService plantService;
    private final LocationService locationService;
    private final PlantSpeciesService plantSpeciesService;
    private final DataAssessment dataAssessment;
    private final String createdBy;

    private final Map<TreeItem<String>, Plant> plantsByNode = new HashMap<>();

    @FXML
    private ListView<String> speciesListView;

    @FXML
    private Label speciesSelectionLabel;

    @FXML
    private ListView<Location> locationListView;

    @FXML
    private TreeView<String> plantTreeView;

    @FXML
    private Label wateringDetailsLabel;

    public FxMainController(
            StartupService startupService,
            PlantService plantService,
            LocationService locationService,
            PlantSpeciesService plantSpeciesService,
            DataAssessment dataAssessment,
            @Value("${app.user.name:System}") String createdBy
    ) {
        this.startupService = startupService;
        this.plantService = plantService;
        this.locationService = locationService;
        this.plantSpeciesService = plantSpeciesService;
        this.dataAssessment = dataAssessment;
        this.createdBy = createdBy;
    }

    @FXML
    public void initialize() {
        var startupData = startupService.loadAllDataAtStart();
        speciesListView.getItems().setAll(startupData.species().stream()
                .map(species -> species.getName() + " (" + species.getBotanicalName() + ")")
                .toList());

        if (!startupData.userMessages().isEmpty()) {
            speciesSelectionLabel.setText("Beim Laden der Startdaten sind Hinweise aufgetreten.");
        }

        locationListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Location location, boolean empty) {
                super.updateItem(location, empty);
                setText(empty || location == null ? null : formatLocation(location));
            }
        });

        refreshLocations();
        refreshPlants();
        plantTreeView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldNode, newNode) -> updateWateringDetails());
    }

    private void updateWateringDetails() {
        Plant plant = getSelectedPlant();
        if (plant == null) {
            wateringDetailsLabel.setText("Wähle eine Pflanze, um das letzte Giessdatum zu sehen.");
            return;
        }

        var date = plant.getLastWateredDate();
        wateringDetailsLabel.setText(date == null
                ? "Kein Giessdatum erfasst."
                : "Zuletzt gegossen: " + date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
    }

    private void refreshPlants() {
        plantsByNode.clear();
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
            String speciesName = plantSpeciesService.findSpeciesById(plant.getPlantSpeciesId())
                    .map(species -> species.getName())
                    .orElse("Art nicht gefunden");
            TreeItem<String> locationNode = locationNodes.get(plant.getLocationId());
            if (locationNode == null) {
                continue;
            }

            AssessmentResult light = dataAssessment.getLightAssessmentForPlant(plant.getId());
            AssessmentResult temperature = dataAssessment.getTemperatureAssessmentForPlant(plant.getId());
            String label = plant.getPersonalName() + " (" + speciesName + ")"
                    + " · Licht: " + assessmentText(light)
                    + " · Temperatur: " + assessmentText(temperature);
            TreeItem<String> plantNode = new TreeItem<>(label);
            locationNode.getChildren().add(plantNode);
            plantsByNode.put(plantNode, plant);
        }

        plantTreeView.setRoot(root);
    }

    private String assessmentText(AssessmentResult result) {
        return suitabilityText(result.suitability()) + " – " + reasonText(result.reason());
    }

    private String suitabilityText(Suitability suitability) {
        return switch (suitability) {
            case SUITABLE -> "passt";
            case PARTIALLY_SUITABLE -> "bedingt passend";
            case NOT_SUITABLE -> "passt nicht";
            case NOT_ASSESSED -> "nicht bewertet";
        };
    }

    private String reasonText(AssessmentReason reason) {
        return switch (reason) {
            case NO_LIGHT_REQUIREMENT -> "Lichtbedarf fehlt";
            case NO_LOCATION_LIGHT_REQUIREMENT -> "Lichtstufe am Standort fehlt";
            case LIGHT_LEVEL_TOO_DARK, LIGHT_ONE_LEVEL_TOO_DARK -> "Standort ist dunkler als benötigt";
            case LIGHT_LEVEL_MATCH -> "Lichtbedarf erfüllt";
            case LIGHT_ONE_LEVEL_TOO_BRIGHT, LIGHT_LEVEL_TOO_BRIGHT -> "Standort ist heller als benötigt";
            case NO_TEMPERATURE_REQUIREMENT -> "Temperaturbedarf fehlt";
            case NO_LOCATION_TEMPERATURE_LEVEL -> "Temperaturstufe am Standort fehlt";
            case TEMPERATURE_LEVEL_TOO_COLD, TEMPERATURE_ONE_LEVEL_TOO_COLD -> "Standort ist kühler als benötigt";
            case TEMPERATURE_LEVEL_MATCH -> "Temperaturbedarf erfüllt";
            case TEMPERATURE_ONE_LEVEL_TOO_WARM, TEMPERATURE_LEVEL_TOO_WARM -> "Standort ist wärmer als benötigt";
            case PLANT_LOCATION_NOT_FOUND -> "Standort der Pflanze nicht gefunden";
            case PLANT_SPECIES_NOT_FOUND -> "Pflanzenart nicht gefunden";
        };
    }

    private Plant getSelectedPlant() {
        TreeItem<String> selectedNode = plantTreeView.getSelectionModel().getSelectedItem();
        return plantsByNode.get(selectedNode);
    }

    private void refreshLocations() {
        locationListView.getItems().setAll(locationService.getAllLocations());
    }

    private String formatLocation(Location location) {
        String spot = location.getSpotName();
        return spot == null || spot.isBlank()
                ? location.getRoomName()
                : location.getRoomName() + " – " + spot;
    }

    @FXML
    private void openLocationDialog() throws IOException {
        showLocationDialog(null);
    }

    private void showLocationDialog(Location location) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/location-dialog.fxml"));
        Stage window = new Stage();
        window.setTitle(location == null ? "Standort hinzufügen" : "Standort bearbeiten");
        window.setScene(new Scene(loader.load()));
        LocationDialogController controller = loader.getController();
        controller.setLocationService(locationService, createdBy);
        if (location != null) {
            controller.fillForm(location);
        }
        window.setOnHidden(event -> {
            refreshLocations();
            refreshPlants();
        });
        window.show();
    }

    @FXML
    private void openPlantDialog() throws IOException {
        if (locationService.getAllLocations().isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    "Lege zuerst über «Standort hinzufügen» einen Standort an.").showAndWait();
            return;
        }
        if (plantSpeciesService.getAllSpecies().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Der Pflanzenartenkatalog enthält keine Arten.").showAndWait();
            return;
        }
        showPlantDialog(null);
    }

    private void showPlantDialog(Plant plant) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/plant-dialog.fxml"));
        Stage window = new Stage();
        window.setTitle(plant == null ? "Pflanze hinzufügen" : "Pflanze bearbeiten");
        window.setScene(new Scene(loader.load()));
        PlantDialogController controller = loader.getController();
        controller.setServices(plantService, plantSpeciesService, locationService, createdBy);
        if (plant != null) {
            controller.fillForm(plant);
        }
        window.setOnHidden(event -> refreshPlants());
        window.show();
    }

    @FXML
    private void editSelectedPlant() throws IOException {
        Plant plant = getSelectedPlant();
        if (plant == null) {
            new Alert(Alert.AlertType.INFORMATION, "Wähle unter «Meine Pflanzen» eine Pflanze aus.").showAndWait();
            return;
        }
        showPlantDialog(plant);
    }

    @FXML
    private void editSelectedLocation() throws IOException {
        Location location = locationListView.getSelectionModel().getSelectedItem();
        if (location == null) {
            new Alert(Alert.AlertType.INFORMATION, "Wähle zuerst einen Standort aus.").showAndWait();
            return;
        }
        showLocationDialog(location);
    }
}
