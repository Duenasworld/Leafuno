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


public class LocationDialogController {

    // Backend-Service für Standorte (wird vom FxMainController übergeben).
    private LocationService locationService;
    private String userName;

    void setServices(LocationService locationService, String userName) {
        this.locationService = locationService;
        this.userName = userName;
    }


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
        lightLevelBox.setConverter(new StringConverter<LightLevel>() {
            @Override
            public String toString(LightLevel level) {
                return level == null ? "" : formatLightLevel(level);
            }

            public LightLevel fromString(String text) {
                throw new UnsupportedOperationException();
            }
        });

        temperatureLevelBox.setConverter(new StringConverter<TemperatureLevel>() {
            @Override
            public String toString(TemperatureLevel level) {
                return level == null ? "" : formatTemperatureLevel(level);
            }

            @Override
            public TemperatureLevel fromString(String text) {
                throw new UnsupportedOperationException();
            }
        });
        lightLevelBox.getItems().

                addAll(LightLevel.values());
        temperatureLevelBox.getItems().

                addAll(TemperatureLevel.values());
    }

    private String formatLightLevel(LightLevel lightLevel) {
        return switch (lightLevel) {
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

    @FXML
    private void handleButtonAction() {
    }

    void fillForm(Location location) {

        saveLocationButton.setText("Speichern");
        saveLocationButton.setDisable(true);

        locationNameField.setText(location.getLocationName());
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
        LocationCreateInput input = new LocationCreateInput(
                locationNameField.getText(),
                spotNameField.getText(),
                lightLevelBox.getValue(),
                temperatureLevelBox.getValue(),
                null,
                userName
        );

        try {
            locationService.createLocation(input);
            cancel();
        } catch (RuntimeException exception) {
            FxExceptionHandler.show(exception);
        }
    }
}
