package com.duenasworld.leafuno.presentation.fx;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Zeigt die Fotos der Pflanzenarten mit Bildnachweis an.
 * JavaFX kann kein WebP anzeigen, deshalb liegen die Fotos
 * der Mobile App zusätzlich als JPG im Ordner species-jpg.
 */
public final class SpeciesImages {

    private static final String IMAGE_FOLDER = "/data/images/species-jpg/";
    private static final String CREDITS_FILE = "/data/images/species/credits.json";
    private static final String PLACEHOLDER = "/branding/leafuno-icon-256.png";

    // Kleine Bilder werden verkleinert geladen, das spart Speicher
    private static final double SMALL_LIMIT = 100;
    private static final double SMALL_LOAD_SIZE = 256;

    // Bereits geladene Bilder wiederverwenden
    private static final Map<String, Image> CACHE = new HashMap<>();

    private static final Map<String, SpeciesImageCredit> CREDITS = loadCredits();

    // Verhindert das Erstellen von Instanzen
    private SpeciesImages() {
    }

    /**
     * Zeigt das Foto einer Pflanzenart in der gewünschten Grösse an.
     * Ohne Foto erscheint das Leafuno-Icon als Platzhalter.
     */
    public static void show(ImageView view, String speciesId,
                            double width, double height) {

        URL photo = photoUrl(speciesId);
        URL url = photo != null
                ? photo
                : SpeciesImages.class.getResource(PLACEHOLDER);

        if (url == null) {
            view.setImage(null);
            return;
        }

        boolean small = Math.max(width, height) <= SMALL_LIMIT;
        double loadSize = small ? SMALL_LOAD_SIZE : 0;

        Image image = CACHE.computeIfAbsent(
                url + "|" + small,
                _ -> new Image(url.toExternalForm(),
                        loadSize, loadSize, true, true)
        );

        view.setImage(image);
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setViewport(centerCrop(
                image.getWidth(), image.getHeight(), width, height));

        // Ecken abrunden
        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(20);
        clip.setArcHeight(20);
        view.setClip(clip);
    }

    /**
     * Gibt die Adresse des Fotos zurück oder null, wenn keines vorhanden ist.
     * Fotos ohne Bildnachweis werden nicht angezeigt.
     */
    static URL photoUrl(String speciesId) {

        if (creditOf(speciesId) == null) {
            return null;
        }

        return SpeciesImages.class.getResource(
                IMAGE_FOLDER + speciesId + ".jpg");
    }

    /**
     * Gibt den Bildnachweis zurück oder null, wenn keiner vorhanden ist.
     */
    static SpeciesImageCredit creditOf(String speciesId) {
        return CREDITS.get(speciesId);
    }

    /**
     * Kurzer Bildnachweis mit Fotograf und Lizenz.
     */
    public static String shortCredit(String speciesId) {

        if (photoUrl(speciesId) == null) {
            return "";
        }

        SpeciesImageCredit credit = creditOf(speciesId);

        return DisplayTexts.text("ui.image.photo") + ": "
                + credit.author() + " · " + credit.license();
    }

    /**
     * Vollständiger Bildnachweis mit Titel, Quelle, Lizenz und Bearbeitung.
     */
    public static String fullCredit(String speciesId) {

        if (photoUrl(speciesId) == null) {
            return "";
        }

        SpeciesImageCredit credit = creditOf(speciesId);
        StringJoiner lines = new StringJoiner("\n");

        lines.add(shortCredit(speciesId));
        lines.add(credit.title());
        lines.add(DisplayTexts.text("ui.image.source")
                + ": " + credit.source());
        lines.add(DisplayTexts.text("ui.image.license")
                + ": " + credit.licenseUrl());
        lines.add(DisplayTexts.text("ui.image.changes")
                + ": " + changesText(credit));

        return lines.toString();
    }

    /**
     * Übersetzt die Angabe zur Bearbeitung und ergänzt die Umwandlung in JPG.
     */
    private static String changesText(SpeciesImageCredit credit) {

        String changes = switch (credit.changes()) {
            case "Resized and converted to WebP" ->
                    DisplayTexts.text("ui.image.changes.resized");
            case "Resized, brightened and converted to WebP" ->
                    DisplayTexts.text("ui.image.changes.brightened");
            case null -> "–";
            default -> credit.changes();
        };

        return changes + "; " + DisplayTexts.text("ui.image.changes.jpg");
    }

    /**
     * Berechnet den mittleren Ausschnitt, damit das Foto
     * die Fläche füllt und nicht verzerrt wird.
     */
    static Rectangle2D centerCrop(double imageWidth, double imageHeight,
                                  double width, double height) {

        double scale = Math.min(imageWidth / width, imageHeight / height);
        double cropWidth = width * scale;
        double cropHeight = height * scale;

        return new Rectangle2D(
                (imageWidth - cropWidth) / 2,
                (imageHeight - cropHeight) / 2,
                cropWidth,
                cropHeight
        );
    }

    /**
     * Lädt die Bildnachweise. Fehlt die Datei oder ist sie ungültig,
     * startet die App trotzdem und zeigt nur Platzhalter an.
     */
    private static Map<String, SpeciesImageCredit> loadCredits() {

        try (InputStream stream =
                     SpeciesImages.class.getResourceAsStream(CREDITS_FILE)) {

            if (stream == null) {
                return new HashMap<>();
            }

            return new HashMap<>(new ObjectMapper().readValue(
                    stream,
                    new TypeReference<Map<String, SpeciesImageCredit>>() {
                    }
            ));

        } catch (IOException | JacksonException failure) {
            return new HashMap<>();
        }
    }
}
