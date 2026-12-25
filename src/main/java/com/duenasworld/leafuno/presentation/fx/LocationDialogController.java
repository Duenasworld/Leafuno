package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.application.dto.LocationUpdateDeleteInput;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.Location;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;


/**
 * Steuert den JavaFX-Dialog zum Anlegen und Bearbeiten von Standorten.
 * Initialisiert die Eingaben und übergibt gespeicherte Standortdaten an die Anwendungsschicht.
 */
public class LocationDialogController {

    // Backend-Service für Standorte (wird vom FxMainController übergeben).
    private LocationService locationService;
    private String userName;

    // Standort, der gerade bearbeitet wird; null heisst: es wird ein neuer Standort angelegt.
    private Location editedLocation;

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
        lightLevelBox.getItems().addAll(LightLevel.values());
        temperatureLevelBox.getItems().addAll(TemperatureLevel.values());
    }

    private String formatLightLevel(LightLevel lightLevel) {
        return DisplayTexts.text("lightLevel", lightLevel);
    }

    private String formatTemperatureLevel(TemperatureLevel temperatureLevel) {
        return DisplayTexts.text("temperatureLevel", temperatureLevel);
    }

    void fillForm(Location location) {

        editedLocation = location;
        saveLocationButton.setText(DisplayTexts.text("ui.common.save"));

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
    private void saveLocation() {
        // Prüfungen macht das Backend; bei einem Fehler zeigt der FxExceptionHandler die Meldung an.
        try {
            if (editedLocation == null) {
                // Neuer Standort
                LocationCreateInput input = new LocationCreateInput(
                        locationNameField.getText(),
                        spotNameField.getText(),
                        lightLevelBox.getValue(),
                        temperatureLevelBox.getValue(),
                        null,
                        userName
                );
                locationService.createLocation(input);
            } else {
                // Bestehender Standort: gleiche ID, neue Werte. Notizen gibt es im Dialog nicht, darum bleiben sie gleich.
                LocationUpdateDeleteInput input = new LocationUpdateDeleteInput(
                        editedLocation.getId(),
                        locationNameField.getText(),
                        spotNameField.getText(),
                        lightLevelBox.getValue(),
                        temperatureLevelBox.getValue(),
                        editedLocation.getLocationNotes(),
                        userName
                );
                locationService.updateLocation(input);
            }
            cancel();
        } catch (RuntimeException exception) {
            FxExceptionHandler.show(exception);
        }
    }
}
