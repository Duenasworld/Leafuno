package com.duenasworld.leafuno.presentation.fx;

import com.duenasworld.leafuno.domain.model.Plant;
import com.duenasworld.leafuno.domain.model.WateringStateReason;
import com.duenasworld.leafuno.domain.model.WateringStateResult;

import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.function.Function;

/**
 * Stellt eine einzelne Pflanze mit ihren
 * Giessinformationen als Karte dar.
 */
public class PlantCardCell extends ListCell<Plant> {

    // Grösse des Fotos auf der Karte
    private static final double PHOTO_SIZE = 76;

    // Foto der Pflanzenart
    private final ImageView photoView = new ImageView();

    // Pflanzeninformationen
    private final Label nameLabel = new Label();
    private final Label speciesLabel = new Label();
    private final Label locationLabel = new Label();

    // Giessinformationen
    private final Label statusLabel = new Label();
    private final Label dateLabel = new Label();

    // Kopfbereich der Pflanzenkarte
    private final HBox header = new HBox(
            10,
            nameLabel,
            statusLabel
    );

    // Texte der Pflanzenkarte
    private final VBox info = new VBox(
            header,
            speciesLabel,
            locationLabel,
            dateLabel
    );

    // Gesamte Pflanzenkarte: Foto links, Texte rechts
    private final HBox card = new HBox(
            photoView,
            info
    );

    // Funktionen zur Ermittlung der Informationen
    private final Function<Plant, String> speciesText;
    private final Function<Plant, String> locationText;
    private final Function<Plant, WateringStateResult> wateringState;

    /**
     * Konstruktor der Pflanzenkarte.
     */
    public PlantCardCell(
            Function<Plant, String> speciesText,
            Function<Plant, String> locationText,
            Function<Plant, WateringStateResult> wateringState) {

        this.speciesText = speciesText;
        this.locationText = locationText;
        this.wateringState = wateringState;

        // Pflanzenname links, Giessstatus rechts
        nameLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        // Texte füllen den Platz neben dem Foto
        info.setMinWidth(0);
        HBox.setHgrow(info, Priority.ALWAYS);

        // Zeilenumbruch erlauben
        statusLabel.setWrapText(true);
        dateLabel.setWrapText(true);

        // CSS-Klassen zuweisen
        card.getStyleClass().add("plant-card");
        info.getStyleClass().add("plant-card-info");
        nameLabel.getStyleClass().add("plant-name");
        speciesLabel.getStyleClass().add("plant-species");
        locationLabel.getStyleClass().add("plant-location");
        statusLabel.getStyleClass().add("plant-watering-status");
        dateLabel.getStyleClass().add("plant-watering-date");

        // Kartenbreite an Listenzelle anpassen
        card.prefWidthProperty().bind(
                widthProperty().subtract(8)
        );
    }

    /**
     * Aktualisiert die Pflanzenkarte.
     */
    @Override
    protected void updateItem(Plant plant, boolean empty) {

        super.updateItem(plant, empty);

        setText(null);

        // Leere Listenzellen zurücksetzen
        if (empty || plant == null) {
            setGraphic(null);
            return;
        }

        // Foto der Pflanzenart anzeigen
        SpeciesImages.show(photoView, plant.getPlantSpeciesId(),
                PHOTO_SIZE, PHOTO_SIZE);

        // Pflanzeninformationen anzeigen
        nameLabel.setText(plant.getPersonalName());
        speciesLabel.setText(speciesText.apply(plant));
        locationLabel.setText(locationText.apply(plant));

        // Giessinformationen anzeigen
        showWatering(wateringState.apply(plant));

        // Fertige Karte anzeigen
        setGraphic(card);
    }

    /**
     * Zeigt Giessstatus und nächstes Giessdatum an.
     */
    private void showWatering(WateringStateResult result) {

        // Aktuellen Giessstatus ermitteln
        var reason = result == null
                ? WateringStateReason.UNKNOWN
                : result.reason();

        // Giessstatus übersetzen
        statusLabel.setText(
                DisplayTexts.text("wateringStateReason", reason)
        );

        // Passende Statusfarbe anwenden
        StatusStyles.applyWatering(statusLabel, reason);

        // Prüfen, ob ein Giessdatum vorhanden ist
        boolean hasDate = result != null
                && result.nextWateringDate() != null;

        dateLabel.setVisible(hasDate);
        dateLabel.setManaged(hasDate);

        if (!hasDate) {
            dateLabel.setText("");
            return;
        }

        // Aktuelle Sprache der Anwendung ermitteln
        Locale locale = DisplayTexts.bundle().getLocale();

        // Deutsche Standardübersetzung berücksichtigen
        if (locale.equals(Locale.ROOT)) {
            locale = Locale.GERMAN;
        }

        // Datum sprachabhängig formatieren
        var formatter = DateTimeFormatter
                .ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(locale);

        // Nächstes Giessdatum anzeigen
        dateLabel.setText(
                DisplayTexts.format(
                        "ui.main.watering.next",
                        result.nextWateringDate().format(formatter)
                )
        );
    }
}