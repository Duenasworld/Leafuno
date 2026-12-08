package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/** Handles location creation in the JavaFX dialog using LocationService. */
public class LocationDialogController {

    private LocationService locationService;
    private String createdBy;

    @FXML
    private TextField locationNameField;

    @FXML
    private TextField spotNameField;

    @FXML
    private ComboBox<LightLevel> lightLevelBox;

    @FXML
    private ComboBox<TemperatureLevel> temperatureLevelBox;

    @FXML
    private Button saveLocationButton;

    @FXML
    private void initialize() {
        lightLevelBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(LightLevel level) {
                return level == null ? "" : formatLightLevel(level);
            }

            @Override
            public LightLevel fromString(String text) {
                throw new UnsupportedOperationException();
            }
        });
        temperatureLevelBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(TemperatureLevel level) {
                return level == null ? "" : formatTemperatureLevel(level);
            }

            @Override
            public TemperatureLevel fromString(String text) {
                throw new UnsupportedOperationException();
            }
        });
        lightLevelBox.getItems().setAll(LightLevel.values());
        temperatureLevelBox.getItems().setAll(TemperatureLevel.values());
    }

    void setLocationService(LocationService locationService, String createdBy) {
        this.locationService = locationService;
        this.createdBy = createdBy;
    }

    private String formatLightLevel(LightLevel level) {
        return switch (level) {
            case SHADE -> "schattig";
            case PARTIAL_SHADE -> "halbschattig";
            case BRIGHT -> "hell";
            case DIRECT_SUN -> "sonnig";
        };
    }

    private String formatTemperatureLevel(TemperatureLevel level) {
        return switch (level) {
            case COOL -> "kühl";
            case NORMAL -> "normal";
            case WARM -> "warm";
        };
    }

    void fillForm(Location location) {
        saveLocationButton.setText("Speichern");
        saveLocationButton.setDisable(true); // Updating locations is not implemented in LocationService yet.
        locationNameField.setText(location.getRoomName());
        spotNameField.setText(location.getSpotName());
        lightLevelBox.setValue(location.getLightLevel());
        temperatureLevelBox.setValue(location.getTemperatureLevel());
    }

    @FXML
    private void cancel() {
        Stage window = (Stage) locationNameField.getScene().getWindow();
        window.close();
    }

    @FXML
    private void addLocation() {
        String name = locationNameField.getText().strip();
        if (name.isBlank()) {
            showWarning("Bitte gib einen Standortnamen ein.");
            return;
        }
        if (name.length() > 40) {
            showWarning("Der Standortname darf höchstens 40 Zeichen lang sein.");
            return;
        }

        LightLevel lightLevel = lightLevelBox.getValue();
        TemperatureLevel temperatureLevel = temperatureLevelBox.getValue();
        if (lightLevel == null || temperatureLevel == null) {
            showWarning("Bitte wähle eine Lichtstufe und eine Temperaturstufe.");
            return;
        }

        LocationCreateInput input = new LocationCreateInput(name, spotNameField.getText(),
                lightLevel, temperatureLevel, "", createdBy);
        var result = locationService.createLocation(input);
        if (!result.userMessages().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, result.userMessages().toString()).showAndWait();
        }
        cancel();
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }
}
