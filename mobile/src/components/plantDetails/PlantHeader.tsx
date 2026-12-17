import { useEffect, useState } from "react";
import { Image, Linking, StyleSheet, Text, View } from "react-native";
import { API_URL } from "../../services/api";
import { colors, globalStyles } from "../../styles/globalStyle";
import type { PlantList } from "../../types/Plant";
import type { PlantSpecies } from "../../types/Species";
import type { Locations } from "../../types/Location";

interface Props {
  plant: PlantList;
  species?: PlantSpecies;
  location?: Locations;
}

interface ImageCredit {
  author: string;
  license: string;
  licenseUrl: string;
  source: string;
}

/** The photo and identifying information at the top of the card. */
const PlantHeader = ({ plant, species, location }: Props) => {
  const [imageFailed, setImageFailed] = useState(false);
  const [credit, setCredit] = useState<ImageCredit | null>(null);

  useEffect(() => {
    let active = true;
    setCredit(null);
    if (!API_URL || !species) return;
    const loadCredit = async () => {
      try {
        const response = await fetch(API_URL + "/species-images/credits.json");
        if (!response.ok) return;
        const credits: Record<string, ImageCredit> = await response.json();
        if (active) setCredit(credits[species.speciesId] ?? null);
      } catch {
        // Image attribution is optional while the server is unavailable.
      }
    };
    void loadCredit();
    return () => { active = false; };
  }, [species]);

  return (
    <>
      <View style={styles.imageContainer}>
        {species && API_URL && !imageFailed ? (
          <Image
            source={{ uri: API_URL + "/species-images/" + encodeURIComponent(species.speciesId) + ".webp" }}
            style={styles.image}
            resizeMode="contain"
            onError={() => setImageFailed(true)}
          />
        ) : (
          <Text style={styles.placeholder}>🌿</Text>
        )}
      </View>

      <View style={styles.body}>
        {credit && !imageFailed && (
          <Text style={styles.credit}>
            <Text accessibilityRole="link" onPress={() => { void Linking.openURL(credit.source).catch(() => {}); }}>{credit.author}</Text>
            {" · "}
            <Text accessibilityRole="link" onPress={() => { void Linking.openURL(credit.licenseUrl).catch(() => {}); }}>{credit.license}</Text>
            {" · WebP"}
          </Text>
        )}
        <Text style={globalStyles.name}>{plant.personalName}</Text>
        {species?.name && <Text style={styles.secondary}>{species.name}</Text>}
        {species?.botanicalName && <Text style={styles.botanical}>{species.botanicalName}</Text>}
        <Text style={styles.location}>{location?.locationName ?? "Standort unbekannt"}</Text>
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
  credit: { fontSize: 12, color: colors.secondaryText, marginBottom: 6, textDecorationLine: "underline" },
  body: { paddingHorizontal: 20, paddingTop: 16 },
  secondary: { fontSize: 16, color: colors.secondaryText, marginTop: 2 },
  botanical: { fontSize: 13, fontStyle: "italic", color: colors.secondaryText, marginTop: 2 },
  location: { fontSize: 13, color: colors.secondaryText, marginTop: 10 },
});

export default PlantHeader;
