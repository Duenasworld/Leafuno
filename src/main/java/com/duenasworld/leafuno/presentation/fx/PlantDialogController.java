package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.InventoryService;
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

    private InventoryService inventoryService;

    @FXML
    private void initialize() {
        lastWateredDatePicker.setValue(LocalDate.now());
    }

    void setInventoryService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
        speciesBox.setConverter(new StringConverter<PlantSpecies>() {
            public String toString(PlantSpecies species) {
                return species == null ? "" : species.getName();
            }

            public PlantSpecies fromString(String text) {
                throw new UnsupportedOperationException();
            }
        });
        speciesBox.getItems().setAll(inventoryService.getAllPlantSpecies());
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
        locationBox.getItems().setAll(inventoryService.getAllLocations());

    }

    void fillForm(Plant plant) {

        savePlantButton.setText("Speichern");
        savePlantButton.setDisable(true);


        personalNameField.setText(plant.getPersonalName());
        lastWateredDatePicker.setValue(plant.getLastWateredDate());

        ownNotesArea.setText(plant.getOwnNotes());
        inventoryService.findPlantSpeciesById(plant.getPlantSpeciesId())
                .ifPresent(speciesBox::setValue);
        inventoryService.findLocationById(plant.getLocationId())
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
                name, species.getId(), location.getId(), lastWateredDate, ownNotes
        );

        try {
            inventoryService.createPlant(input);
        } catch (RuntimeException exception) {
            System.getLogger(PlantDialogController.class.getName())
                    .log(System.Logger.Level.ERROR, "Pflanze konnte nicht gespeichert werden.", exception);
            new Alert(Alert.AlertType.ERROR,
                    "Die Pflanze konnte nicht gespeichert werden.").showAndWait();
            return;
        }

        cancel();
    }
}
