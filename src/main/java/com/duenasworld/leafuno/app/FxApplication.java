package com.duenasworld.leafuno.app;

import com.duenasworld.leafuno.presentation.fx.DisplayTexts;
import com.duenasworld.leafuno.presentation.fx.StartDialogController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.ListChangeListener;
import javafx.scene.control.DialogPane;
import javafx.scene.image.Image;
import javafx.stage.Window;

/**
 * FxApplication – der Regisseur - Das eigentliche Fenster. Sie erbt von Application und steuert den
 * Lebenszyklus:
 * <p>
 * start(): zeigt beim ersten Start den Startdialog, startet danach Spring
 * (Server und Services) und öffnet das Hauptfenster
 * stop():  fährt Spring herunter, wenn das Fenster geschlossen wird
 */
public class FxApplication extends Application {

    // Auflösungen des App-Icons: Das Betriebssystem wählt für Titelleiste und Taskleiste die passende.
    private static final List<Integer> ICON_SIZES = List.of(16, 32, 48, 64, 128, 256);

    private ConfigurableApplicationContext springContext;


    @Override
    public void start(Stage stage) throws Exception {

        // Das Schliessen des Startdialogs soll die App nicht beenden.
        Platform.setImplicitExit(false);

        // Vor dem ersten Fenster, damit auch der Startdialog das App-Icon erhält.
        registerWindowBranding();

        UserSettingsFile settingsFile = new UserSettingsFile();
        if (!settingsFile.exists()) {
            boolean saved = showStartDialog(settingsFile);
            if (!saved) {
                Platform.exit();
                return;
            }
        }

        // Erst jetzt starten: Spring liest dabei die gespeicherten Einstellungen.
        springContext = new SpringApplicationBuilder(LeafunoApplication.class).run();

        // Mit der Sprachdatei laden: Texte mit % im FXML werden übersetzt.
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/plant-view.fxml"), DisplayTexts.bundle());
        loader.setControllerFactory(springContext::getBean);
        // Startgrösse für einen Notebook-Bildschirm; wird das Fenster schmaler, brechen die Buttons oben in eine zweite Zeile um.
        Scene scene = new Scene(loader.load(), 1280, 780);
        stage.setScene(scene);
        stage.setTitle("Leafuno");
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.show();

        // Ab jetzt gilt wieder: Hauptfenster zu = App zu (NFA-01).
        Platform.setImplicitExit(true);

    }

    /**
     * Gibt jedem neu geöffneten Fenster das Leafuno-App-Icon
     * und jeder Dialogmeldung zusätzlich das Leafuno-Design.
     */
    private void registerWindowBranding() {

        List<Image> appIcons = loadAppIcons();
        URL css = getClass().getResource("/fxml/leafuno.css");

        // Neu geöffnete Fenster erkennen
        Window.getWindows().addListener(
                (ListChangeListener<Window>) change -> {

                    while (change.next()) {

                        for (Window window : change.getAddedSubList()) {

                            // Kontextmenüs und Tooltips sind keine Stage und brauchen kein Icon
                            if (window instanceof Stage stage) {
                                stage.getIcons().setAll(appIcons);
                            }

                            // CSS nur auf Dialogfenster anwenden
                            if (css != null
                                    && window.getScene() != null
                                    && window.getScene().getRoot() instanceof DialogPane pane
                                    && !pane.getStylesheets().contains(css.toExternalForm())) {

                                pane.getStylesheets().add(css.toExternalForm());
                            }
                        }
                    }
                });
    }

    /**
     * Lädt das offizielle App-Icon in allen Auflösungen aus dem Classpath.
     * Fehlt eine Datei, startet die App trotzdem und schreibt eine Warnung ins Log.
     */
    private List<Image> loadAppIcons() {

        List<Image> icons = new ArrayList<>();

        for (int size : ICON_SIZES) {

            String path = "/branding/leafuno-icon-" + size + ".png";
            URL url = getClass().getResource(path);

            if (url == null) {
                System.getLogger(FxApplication.class.getName())
                        .log(System.Logger.Level.WARNING, "App icon not found: " + path);
            } else {
                icons.add(new Image(url.toExternalForm()));
            }
        }
        return icons;
    }

    /**
     * Zeigt den Startdialog und gibt zurück, ob gespeichert wurde.
     */

    private boolean showStartDialog(UserSettingsFile settingsFile) throws IOException {
        // Mit der Sprachdatei laden; DisplayTexts funktioniert auch ohne Spring, das hier noch nicht läuft.
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/start-dialog.fxml"), DisplayTexts.bundle());
        Scene scene = new Scene(loader.load());
        StartDialogController controller = loader.getController();
        controller.setSettingsFile(settingsFile);

        Stage dialog = new Stage();
        dialog.setTitle(DisplayTexts.text("ui.start.title"));
        dialog.setScene(scene);
        dialog.showAndWait();
        return controller.isSaved();
    }


    @Override
    public void stop() {
        if (springContext != null) {
            springContext.close();
        }
    }
}
