package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.application.StartupService;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import org.springframework.stereotype.Component;

/**
 * Connects the JavaFX plant view to application services.
 * Spring creates this controller so its services can be injected while the FXML view is loaded.
 */
@Component
public class FxMainController {

    private final StartupService startupService;

    public FxMainController(StartupService startupService) {
        this.startupService = startupService;
    }

    @FXML
    private ListView<String> speciesListView;

    @FXML
    public void initialize() {
        var result = startupService.loadAllDataAtStart();

        speciesListView.getItems().setAll(
                result.species().stream()
                        .map(species -> species.getName()
                                + " (" + species.getBotanicalName() + ")")
                        .toList()
        );
    }
}
