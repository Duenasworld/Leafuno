package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.InventoryService;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import javafx.util.StringConverter;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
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

    private InventoryService inventoryService;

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

    @FXML
    private void cancel() {
        Stage window = (Stage) personalNameField.getScene().getWindow();
        window.close();
    }

    @FXML
    private void addPlant() {
        String name = personalNameField.getText();
        PlantSpecies species = speciesBox.getValue();
        Location location = locationBox.getValue();
        LocalDate lastWateredDate = lastWateredDatePicker.getValue();
        String ownNotes = ownNotesArea.getText();

        if (species == null || location == null) {
            return;
        }
    }
}
