/**
 * Zeigt Bild, Pflanzenname, Art und Standort in der Detailansicht.
 * Der Artenname öffnet den Katalog und das Bild lässt sich vergrössern.
 */
import ImageAttribution from "@/components/ImageAttribution";
import { useImageCredit } from "@/hooks/useImageCredit";
import ImagePreview from "@/components/ImagePreview";
import { speciesImageUrl } from "@/services/speciesImage";
import { router } from "expo-router";
import { useState } from "react";
import { Image, Pressable, StyleSheet, Text, View } from "react-native";
import { API_URL } from "../../services/api";
import { colors, globalStyles } from "../../styles/globalStyle";
import type { PlantList } from "../../types/Plant";
import type { PlantSpecies } from "../../types/Species";
import type { Locations } from "../../types/Location";

interface Props {
  plant: PlantList;
  species?: PlantSpecies;
  location?: Locations;
  translations: Record<string, string>;
}

/** The photo and identifying information at the top of the card. */
const PlantHeader = ({ plant, species, location, translations }: Props) => {
  const [imageFailed, setImageFailed] = useState(false);
  const credit = useImageCredit(species?.speciesId);

  return (
    <>
      <View style={styles.imageContainer}>
        {species && API_URL && credit && !imageFailed ? (
          <ImagePreview uri={speciesImageUrl(species.speciesId)} name={species.name} translations={translations} credit={credit}>
            <Image source={{ uri: speciesImageUrl(species.speciesId) }} style={styles.image}
              resizeMode="contain" onError={() => setImageFailed(true)} />
          </ImagePreview>
        ) : (
          <Text style={styles.placeholder}>🌿</Text>
        )}
      </View>

      {species && API_URL && !imageFailed && credit && <ImageAttribution credit={credit} translations={translations} />}

      <View style={styles.body}>
        <Text style={globalStyles.name}>{plant.personalName}</Text>
        {species && (
          <Pressable accessibilityRole="link" onPress={() => router.push({
            pathname: "/species-details",
            params: { id: species.speciesId },
          })}>
            <Text style={styles.speciesLink}>{species.name} ›</Text>
            {!!species.botanicalName && <Text style={styles.botanical}>{species.botanicalName}</Text>}
          </Pressable>
        )}
        <Text style={styles.location}>{location?.locationName ?? translations["ui.mobile.unknownLocation"] ?? "Standort unbekannt"}</Text>
      </View>
    </>
  );
};

const styles = StyleSheet.create({
  imageContainer: {
    height: 220,
    backgroundColor: "#DDE8D5",
    alignItems: "center",
    justifyContent: "center",
  },
  image: { width: "100%", height: "100%" },
  placeholder: { fontSize: 64 },
  body: { paddingHorizontal: 20, paddingTop: 16 },
  speciesLink: { fontSize: 16, color: colors.primary, marginTop: 2, textDecorationLine: "underline" },
  secondary: { fontSize: 16, color: colors.secondaryText, marginTop: 2 },
  botanical: { fontSize: 13, fontStyle: "italic", color: colors.secondaryText, marginTop: 2 },
  location: { fontSize: 13, color: colors.secondaryText, marginTop: 10 },
});

export default PlantHeader;
