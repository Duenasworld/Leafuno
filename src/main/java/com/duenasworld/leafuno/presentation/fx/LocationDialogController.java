package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.LocationService;
import com.duenasworld.leafuno.application.dto.CRUDResult;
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

    // Höchstlänge für den Standortnamen, wird geprüft und in der Fehlermeldung angezeigt.
    private static final int MAX_NAME_LENGTH = 40;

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
        lightLevelBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(LightLevel level) {
                return level == null ? "" : formatLightLevel(level);
            }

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
        lightLevelBox.getItems().

                addAll(LightLevel.values());
        temperatureLevelBox.getItems().

                addAll(TemperatureLevel.values());
    }

    private String formatLightLevel(LightLevel lightLevel) {
        return DisplayTexts.text("lightLevel", lightLevel);
    }

    private String formatTemperatureLevel(TemperatureLevel temperatureLevel) {
        return DisplayTexts.text("temperatureLevel", temperatureLevel);
    }

    void fillForm(Location location) {

        saveLocationButton.setText(DisplayTexts.text("ui.common.save"));
        saveLocationButton.setDisable(true);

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
        String name = locationNameField.getText();
        if (name.isBlank()) {
            new Alert(Alert.AlertType.WARNING,
                    DisplayTexts.text("ui.location.error.nameMissing")).showAndWait();
            return;
        }
        if (name.length() > MAX_NAME_LENGTH) {
            new Alert(Alert.AlertType.WARNING,
                    DisplayTexts.format("ui.location.error.nameTooLong", MAX_NAME_LENGTH)).showAndWait();
            return;
        }

        String spotName = spotNameField.getText();
        LightLevel lightLevel = lightLevelBox.getValue();
        TemperatureLevel temperatureLevel = temperatureLevelBox.getValue();

        if (lightLevel == null || temperatureLevel == null) {
            new Alert(Alert.AlertType.WARNING,
                    DisplayTexts.text("ui.location.error.levelsMissing")).showAndWait();
            return;
        }
        // Notizen zum Standort gibt es im Dialog (noch) nicht, darum null.
        LocationCreateInput input = new LocationCreateInput(
                name, spotName, lightLevel, temperatureLevel, null, userName);

        CRUDResult<Location> result;
        try {
            result = locationService.createLocation(input);
        } catch (RuntimeException exception) {
            // Unerwarteter Fehler: Details nur ins Log, allgemeine Meldung für die Person.
            System.getLogger(LocationDialogController.class.getName())
                    .log(System.Logger.Level.ERROR, "Standort konnte nicht gespeichert werden.", exception);
            new Alert(Alert.AlertType.ERROR,
                    DisplayTexts.text("ui.location.error.saveFailed")).showAndWait();
            return;
        }

        // Leere Meldungsliste = gespeichert. Sonst (z. B. Standort existiert schon) bleibt der Dialog offen.
        if (!result.userMessages().isEmpty()) {
            System.getLogger(LocationDialogController.class.getName())
                    .log(System.Logger.Level.WARNING, "Standort nicht gespeichert: " + result.userMessages());
            new Alert(Alert.AlertType.ERROR,
                    DisplayTexts.text("ui.location.error.saveFailed")).showAndWait();
            return;
        }

        cancel();
    }
}
