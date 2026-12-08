package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.PlantService;
import com.duenasworld.leafuno.application.PlantSpeciesService;
import com.duenasworld.leafuno.application.dto.CRUDResult;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import javafx.fxml.FXML;
import javafx.stage.Stage;

import java.time.LocalDate;


public class PlantDialogController {

    @FXML
    TextField personalNameField;

    @FXML
    private ComboBox<PlantSpecies> speciesBox;

    @FXML
    private ComboBox<Location> locationBox;

    @FXML
    private DatePicker lastWateredDatePicker;

    @FXML
    private TextArea ownNotesArea;

    @FXML
    private Button savePlantButton;

    // Backend-Services, die der Dialog braucht (werden vom FxMainController übergeben).
    private PlantService plantService;
    private PlantSpeciesService plantSpeciesService;
    private LocationService locationService;
    private String userName;

    @FXML
    private void initialize() {
        lastWateredDatePicker.setValue(LocalDate.now());
    }

    void setServices(PlantService plantService,
                     PlantSpeciesService plantSpeciesService,
                     LocationService locationService,
                     String userName) {
        this.plantService = plantService;
        this.plantSpeciesService = plantSpeciesService;
        this.locationService = locationService;
        this.userName = userName;
        speciesBox.setConverter(new StringConverter<PlantSpecies>() {
            public String toString(PlantSpecies species) {
                return species == null ? "" : species.getName();
            }

            public PlantSpecies fromString(String text) {
                throw new UnsupportedOperationException();
            }
        });
        speciesBox.getItems().setAll(plantSpeciesService.getAllSpecies());
        locationBox.setConverter(new StringConverter<Location>() {
            public String toString(Location location) {
                if (location == null) {
                    return "";
                }
                String spot = location.getSpotName();
                return spot == null || spot.isBlank()
                        ? location.getRoomName()
                        : location.getRoomName() + " - " + spot;
            }

            public Location fromString(String text) {
                throw new UnsupportedOperationException();
            }
        });
        locationBox.getItems().setAll(locationService.getAllLocations());

    }

    void fillForm(Plant plant) {

        savePlantButton.setText("Speichern");
        savePlantButton.setDisable(true);


        personalNameField.setText(plant.getPersonalName());
        lastWateredDatePicker.setValue(plant.getLastWateredDate());

        ownNotesArea.setText(plant.getPlantNotes());
        plantSpeciesService.findSpeciesById(plant.getPlantSpeciesId())
                .ifPresent(speciesBox::setValue);
        locationService.findLocationById(plant.getLocationId())
                .ifPresent(locationBox::setValue);
    }

    @FXML
    private void cancel() {
        Stage window = (Stage) personalNameField.getScene().getWindow();
        window.close();
    }

    @FXML
    private void addPlant() {
        String name = personalNameField.getText().strip();

        if (name.isBlank()) {
            new Alert(Alert.AlertType.WARNING,
                    "Bitte gib einen Pflanzennamen ein").showAndWait();
            return;

        }

        if (name.length() > 40) {
            new Alert(Alert.AlertType.WARNING,
                    "Der Pflanzenname darf höchstens 40 Zeichen lang sein.").showAndWait();
            return;
        }

        PlantSpecies species = speciesBox.getValue();
        Location location = locationBox.getValue();
        LocalDate lastWateredDate = lastWateredDatePicker.getValue();

        if (lastWateredDate != null && lastWateredDate.isAfter(LocalDate.now())) {
            new Alert(Alert.AlertType.WARNING,
                    "Das letzte Giessdatum darf nicht in der Zukunft liegen.").showAndWait();
            return;
        }

        String ownNotes = ownNotesArea.getText();

        if (species == null || location == null) {
            new Alert(Alert.AlertType.WARNING,
                    "Bitte wähle eine Pflanzenart und einen Standort.").showAndWait();
            return;
        }
        PlantCreateInput input = new PlantCreateInput(
                name, species.getId(), location.getId(), lastWateredDate, ownNotes, userName
        );

        CRUDResult<Plant> result;
        try {
            result = plantService.createPlant(input);
        } catch (RuntimeException exception) {
            // Unerwarteter Fehler: Details nur ins Log, allgemeine Meldung für die Person.
            System.getLogger(PlantDialogController.class.getName())
                    .log(System.Logger.Level.ERROR, "Pflanze konnte nicht gespeichert werden.", exception);
            new Alert(Alert.AlertType.ERROR,
                    "Die Pflanze konnte nicht gespeichert werden.").showAndWait();
            return;
        }

        // Das Backend meldet Probleme (z. B. Name schon vergeben, Speicherfehler) als Liste von Meldungen.
        // Leere Liste = gespeichert. Sonst bleibt der Dialog offen.
        if (!result.userMessages().isEmpty()) {
            System.getLogger(PlantDialogController.class.getName())
                    .log(System.Logger.Level.WARNING, "Pflanze nicht gespeichert: " + result.userMessages());
            new Alert(Alert.AlertType.ERROR,
                    "Die Pflanze konnte nicht gespeichert werden.").showAndWait();
            return;
        }

        cancel();
    }
}
