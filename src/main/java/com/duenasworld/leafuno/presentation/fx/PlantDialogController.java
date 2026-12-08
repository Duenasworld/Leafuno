package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.PlantService;
import com.duenasworld.leafuno.application.PlantSpeciesService;
import com.duenasworld.leafuno.application.dto.PlantCreateInput;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.PlantSpecies;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;

/** Handles plant creation in the JavaFX dialog using the split application services. */
public class PlantDialogController {

    @FXML
    private TextField personalNameField;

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

    private PlantService plantService;
    private PlantSpeciesService plantSpeciesService;
    private LocationService locationService;
    private String createdBy;

    void setServices(PlantService plantService, PlantSpeciesService plantSpeciesService,
                     LocationService locationService, String createdBy) {
        this.plantService = plantService;
        this.plantSpeciesService = plantSpeciesService;
        this.locationService = locationService;
        this.createdBy = createdBy;

        speciesBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(PlantSpecies species) {
                return species == null ? "" : species.getName();
            }

            @Override
            public PlantSpecies fromString(String text) {
                throw new UnsupportedOperationException();
            }
        });
        speciesBox.getItems().setAll(plantSpeciesService.getAllSpecies());

        locationBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Location location) {
                if (location == null) {
                    return "";
                }
                String spot = location.getSpotName();
                return spot == null || spot.isBlank()
                        ? location.getRoomName()
                        : location.getRoomName() + " – " + spot;
            }

            @Override
            public Location fromString(String text) {
                throw new UnsupportedOperationException();
            }
        });
        locationBox.getItems().setAll(locationService.getAllLocations());
    }

    void fillForm(Plant plant) {
        savePlantButton.setText("Speichern");
        savePlantButton.setDisable(true); // Updating plants is not implemented in PlantService yet.
        personalNameField.setText(plant.getPersonalName());
        lastWateredDatePicker.setValue(plant.getLastWateredDate());
        ownNotesArea.setText(plant.getPlantNotes());
        plantSpeciesService.findSpeciesById(plant.getPlantSpeciesId()).ifPresent(speciesBox::setValue);
        locationService.findLocationById(plant.getLocationId()).ifPresent(locationBox::setValue);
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
            showWarning("Bitte gib einen Pflanzennamen ein.");
            return;
        }
        if (name.length() > 40) {
            showWarning("Der Pflanzenname darf höchstens 40 Zeichen lang sein.");
            return;
        }

        PlantSpecies species = speciesBox.getValue();
        Location location = locationBox.getValue();
        LocalDate lastWateredDate = lastWateredDatePicker.getValue();
        if (lastWateredDate != null && lastWateredDate.isAfter(LocalDate.now())) {
            showWarning("Das letzte Giessdatum darf nicht in der Zukunft liegen.");
            return;
        }
        if (species == null || location == null) {
            showWarning("Bitte wähle eine Pflanzenart und einen Standort.");
            return;
        }

        PlantCreateInput input = new PlantCreateInput(name, species.getId(), location.getId(),
                lastWateredDate, ownNotesArea.getText(), createdBy);
        var result = plantService.createPlant(input);
        if (!result.userMessages().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, result.userMessages().toString()).showAndWait();
        }
        cancel();
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }
}
