package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.InventoryService;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import org.springframework.stereotype.Component;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * FxMainController – der Fernbedienung der Oberfläche
 * Gehört zur FXML-Datei: Alle Buttons, Labels und Eingabefelder aus plant-view.fxml steuert man über ihn.
 * Wegen @Component ist auch er eine Spring-Bean – deshalb kannst du ihm Services übergeben.
 */


@Component
public class FxMainController {

//    private final HelloService helloService;
//
//    public FxMainController(HelloService helloService) {
//        this.helloService = helloService;
//    }
//
//    @FXML
//    private Label welcomeLabel;

//    @FXML
//    public void initialize() {
//        welcomeLabel.setText(helloService.greet());
//    }

    private final InventoryService inventoryService;

    public FxMainController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @FXML
    private ListView<String> speciesListView;

    @FXML
    private ListView<String> locationListView;

    @FXML
    public void initialize() {
        speciesListView.getItems().setAll(
                inventoryService.getAllPlantSpecies().stream()
                        .map(species -> species.getName()
                                + " (" + species.getBotanicalName() + ")")
                        .toList()
        );
        refreshLocations();
    }


    private void refreshLocations() {
        locationListView.getItems().setAll(
                inventoryService.getAllLocations().stream()
                        .map(location -> {
                            String spot = location.getSpotName();
                            return spot == null || spot.isBlank()
                                    ? location.getRoomName()
                                    : location.getRoomName() + " – " + spot;
                        })
                        .toList()
        );
    }

    @FXML
    private void openLocationDialog() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/location-dialog.fxml"));

        Stage window = new Stage(); //Neues JavaFX-Fenster wird erzeugt
        window.setTitle("Standort hinzufügen"); // Text für den Titelleiste wird festgelegt
        window.setScene(new Scene(loader.load())); //setScene erstellt eine Szene und legt es in einer fenster fest.
        LocationDialogController locationDialogController = loader.getController();
        locationDialogController.setInventoryService(inventoryService);
        window.setOnHidden(event -> refreshLocations());
        window.show(); // mach das vorbereitete Fenster sichtbar sobald openLocationDialog aufgerufen wird.
    }

    @FXML
    private void openPlantDialog() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/plant-dialog.fxml"));

        Stage window = new Stage();
        window.setTitle("Pflanzen hinzufügen");
        window.setScene(new Scene(loader.load()));
        PlantDialogController dialogController = loader.getController();
        dialogController.setInventoryService(inventoryService);
        window.show();
    }
}
