package com.duenasworld.leafuno.presentation.fx;

import javafx.geometry.Rectangle2D;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpeciesImagesTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "aloe_vera", "beaucarnea_recurvata", "chlorophytum_comosum",
            "crassula_ovata", "dracaena_trifasciata", "epipremnum_aureum",
            "ficus_elastica", "ficus_lyrata", "howea_forsteriana",
            "monstera_deliciosa", "philodendron_scandens", "pilea_peperomioides",
            "spathiphyllum_wallisii", "strelitzia_nicolai", "zamioculcas_zamiifolia"
    })
    void everyDefaultSpeciesHasPhotoAndCredit(String speciesId) {
        assertNotNull(SpeciesImages.photoUrl(speciesId));
        assertNotNull(SpeciesImages.creditOf(speciesId).author());
        assertNotNull(SpeciesImages.creditOf(speciesId).license());
    }

    @Test
    void unknownSpeciesHasNoPhotoAndNoCredit() {
        assertNull(SpeciesImages.photoUrl("unknown_species"));
        assertNull(SpeciesImages.photoUrl(null));
        assertEquals("", SpeciesImages.shortCredit("unknown_species"));
        assertEquals("", SpeciesImages.fullCredit("unknown_species"));
    }

    @Test
    void fullCreditContainsAuthorLicenseAndSource() {
        String credit = SpeciesImages.fullCredit("monstera_deliciosa");

        assertTrue(credit.contains("kallerna"));
        assertTrue(credit.contains("CC BY-SA 4.0"));
        assertTrue(credit.contains("https://commons.wikimedia.org/"));
    }

    @Test
    void cropsTheMiddleOfAPortraitPhoto() {
        assertEquals(new Rectangle2D(0, 100, 600, 600),
                SpeciesImages.centerCrop(600, 800, 50, 50));
    }

    @Test
    void cropsTheMiddleOfALandscapePhoto() {
        assertEquals(new Rectangle2D(100, 0, 600, 600),
                SpeciesImages.centerCrop(800, 600, 50, 50));
    }
}
