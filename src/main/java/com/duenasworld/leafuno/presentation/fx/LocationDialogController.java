package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.InventoryService;
import com.duenasworld.leafuno.application.dto.LocationCreateInput;
import com.duenasworld.leafuno.domain.model.LightLevel;
import com.duenasworld.leafuno.domain.model.TemperatureLevel;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LocationDialogController {

    private InventoryService inventoryService;

    void setInventoryService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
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
    private void initialize() {
        lightLevelBox.getItems().addAll(LightLevel.values());
        temperatureLevelBox.getItems().addAll(TemperatureLevel.values());
    }

    @FXML
    private void handleButtonAction() {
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
            return;
        }
        String spotName = spotNameField.getText();
        LightLevel lightLevel = lightLevelBox.getValue();
        TemperatureLevel temperatureLevel = temperatureLevelBox.getValue();

        if (lightLevel == null || temperatureLevel == null) {
            return;
        }
        LocationCreateInput input = new LocationCreateInput(name, spotName, lightLevel, temperatureLevel);
        inventoryService.createLocation(input);
        cancel();
    }
}
